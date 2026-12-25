package com.bioterra.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.bioterra.game.BioTerraGame;
import com.bioterra.game.world.Chunk;
import com.bioterra.game.world.ChunkManager;
import com.bioterra.game.world.TileType;

/**
 * Main game screen for BioTerra.
 * Renders the chunked tile world through an {@link OrthographicCamera} and
 * lets the player pan the view and break/place tiles with the mouse.
 */
public class GameScreen implements Screen {
    private static final Color BACKGROUND_COLOR = new Color(0.10f, 0.12f, 0.15f, 1f);
    private static final float CAMERA_PAN_SPEED = 320f; // pixels per second

    private final BioTerraGame game;

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture whitePixel;
    private ChunkManager chunkManager;

    private final Vector3 touchPoint = new Vector3();
    private int hoveredTileX;
    private int hoveredTileY;
    private TileType selectedPlaceTile = TileType.DIRT;

    private float deltaTime;

    public GameScreen(BioTerraGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(BioTerraGame.GAME_WIDTH, BioTerraGame.GAME_HEIGHT, camera);
        // Start a few tiles above the surface line (world tile y = 0) so both sky and ground are visible.
        camera.position.set(0f, 6 * ChunkManager.TILE_SIZE, 0f);
        camera.update();

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        whitePixel = createWhitePixel();
        chunkManager = new ChunkManager();

        Gdx.app.log("GameScreen", "Game screen shown");
    }

    private Texture createWhitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void render(float delta) {
        deltaTime = Math.min(delta, 0.05f); // Clamp delta time to avoid physics jumps

        handleInput(deltaTime);
        camera.update();

        Gdx.gl.glClearColor(BACKGROUND_COLOR.r, BACKGROUND_COLOR.g, BACKGROUND_COLOR.b, BACKGROUND_COLOR.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Array<Chunk> visibleChunks = chunkManager.getVisibleChunks(camera);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Chunk chunk : visibleChunks) {
            renderChunk(chunk);
        }
        batch.end();

        renderHoverHighlight();

        Gdx.app.log("GameScreen", "FPS: " + Gdx.graphics.getFramesPerSecond()
                + ", Delta: " + String.format("%.4f", deltaTime)
                + ", Chunks: " + visibleChunks.size
                + ", Hover: (" + hoveredTileX + "," + hoveredTileY + ")"
                + ", Selected: " + selectedPlaceTile.displayName);
    }

    private void renderChunk(Chunk chunk) {
        for (int lx = 0; lx < Chunk.CHUNK_SIZE; lx++) {
            int worldTileX = chunk.chunkX * Chunk.CHUNK_SIZE + lx;
            float px = worldTileX * ChunkManager.TILE_SIZE;

            for (int ly = 0; ly < Chunk.CHUNK_SIZE; ly++) {
                TileType foreground = chunk.getForeground(lx, ly);
                int worldTileY = chunk.chunkY * Chunk.CHUNK_SIZE + ly;
                float py = worldTileY * ChunkManager.TILE_SIZE;

                if (foreground != TileType.EMPTY) {
                    batch.setColor(foreground.color);
                    batch.draw(whitePixel, px, py, ChunkManager.TILE_SIZE, ChunkManager.TILE_SIZE);
                    continue;
                }

                TileType background = chunk.getBackground(lx, ly);
                if (background != TileType.EMPTY) {
                    Color bg = background.color;
                    batch.setColor(bg.r * 0.4f, bg.g * 0.4f, bg.b * 0.4f, 1f);
                    batch.draw(whitePixel, px, py, ChunkManager.TILE_SIZE, ChunkManager.TILE_SIZE);
                }
            }
        }
    }

    private void renderHoverHighlight() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(hoveredTileX * ChunkManager.TILE_SIZE, hoveredTileY * ChunkManager.TILE_SIZE,
                ChunkManager.TILE_SIZE, ChunkManager.TILE_SIZE);
        shapeRenderer.end();
    }

    private void handleInput(float delta) {
        updateHoveredTile();

        float panDistance = CAMERA_PAN_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            camera.position.x -= panDistance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            camera.position.x += panDistance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            camera.position.y += panDistance;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            camera.position.y -= panDistance;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) selectedPlaceTile = TileType.DIRT;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) selectedPlaceTile = TileType.STONE;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) selectedPlaceTile = TileType.STEEL;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) selectedPlaceTile = TileType.INFECTED_SOIL;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            chunkManager.breakTile(hoveredTileX, hoveredTileY);
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            chunkManager.placeTile(hoveredTileX, hoveredTileY, selectedPlaceTile);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.returnToTitle();
        }
    }

    /** Converts the current mouse screen position into world-tile coordinates. */
    private void updateHoveredTile() {
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        camera.unproject(touchPoint);
        hoveredTileX = MathUtils.floor(touchPoint.x / ChunkManager.TILE_SIZE);
        hoveredTileY = MathUtils.floor(touchPoint.y / ChunkManager.TILE_SIZE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (whitePixel != null) whitePixel.dispose();
    }
}
