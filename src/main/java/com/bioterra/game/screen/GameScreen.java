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
import com.bioterra.game.core.FixedTimestep;
import com.bioterra.game.entities.Player;
import com.bioterra.game.world.Chunk;
import com.bioterra.game.world.ChunkManager;
import com.bioterra.game.world.LightingSystem;
import com.bioterra.game.world.PointLight;
import com.bioterra.game.world.TileType;

/**
 * Main game screen for BioTerra.
 * Renders the chunked tile world through an {@link OrthographicCamera},
 * runs the player's physics on a fixed timestep, follows the player with
 * a look-ahead camera, composites the {@link LightingSystem}'s darkness
 * and flashlight cone over the scene, and lets the player break/place
 * tiles with the mouse.
 */
public class GameScreen implements Screen {
    private static final Color BACKGROUND_COLOR = new Color(0.10f, 0.12f, 0.15f, 1f);
    private static final Color PLAYER_COLOR = new Color(0.25f, 0.85f, 0.90f, 1f);

    private static final float CAMERA_LOOK_AHEAD = 48f; // pixels, along the aim direction
    private static final float CAMERA_SMOOTHING = 6f; // higher = snappier camera follow

    private final BioTerraGame game;

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture whitePixel;
    private ChunkManager chunkManager;
    private Player player;
    private LightingSystem lighting;
    private final FixedTimestep fixedTimestep = new FixedTimestep();

    private final Vector3 touchPoint = new Vector3();
    private float mouseWorldX;
    private float mouseWorldY;
    private int hoveredTileX;
    private int hoveredTileY;
    private TileType selectedPlaceTile = TileType.DIRT;
    private boolean jumpRequested;

    private float deltaTime;

    public GameScreen(BioTerraGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(BioTerraGame.GAME_WIDTH, BioTerraGame.GAME_HEIGHT, camera);

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        whitePixel = createWhitePixel();
        chunkManager = new ChunkManager();

        // Spawn standing on the surface layer (world tile y = 0 is solid ground).
        player = new Player(0f, ChunkManager.TILE_SIZE);
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        camera.update();

        lighting = new LightingSystem();
        lighting.create();
        lighting.resize(BioTerraGame.GAME_WIDTH, BioTerraGame.GAME_HEIGHT);
        setupWorldLights();

        Gdx.app.log("GameScreen", "Game screen shown");
    }

    /** Hand-placed lights for the initial test area: a stable safe-room bulb and a flickering failing emergency light. */
    private void setupWorldLights() {
        PointLight safeRoomBulb = new PointLight(player.getCenterX(), player.getCenterY() + 40f, 150f,
                new Color(0.95f, 0.85f, 0.65f, 1f));
        safeRoomBulb.intensity = 1f;
        lighting.getLights().add(safeRoomBulb);

        PointLight emergencyLight = new PointLight(player.getCenterX() + 10 * ChunkManager.TILE_SIZE,
                player.getCenterY() + 20f, 110f, new Color(0.55f, 0.85f, 0.55f, 1f));
        emergencyLight.intensity = 0.8f;
        emergencyLight.flickers = true;
        emergencyLight.flickerSeed = 3.1f;
        lighting.getLights().add(emergencyLight);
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

        handleInput();
        runPhysicsSteps();
        updatePlayerAim();
        updateCameraFollow(deltaTime);
        camera.update();

        Array<Chunk> visibleChunks = chunkManager.getVisibleChunks(camera);

        lighting.update(deltaTime);
        lighting.syncEnvironmentLights(visibleChunks);
        lighting.renderLightPass(camera, chunkManager, player);

        Gdx.gl.glClearColor(BACKGROUND_COLOR.r, BACKGROUND_COLOR.g, BACKGROUND_COLOR.b, BACKGROUND_COLOR.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Chunk chunk : visibleChunks) {
            renderChunk(chunk);
        }
        renderPlayer();
        batch.end();

        lighting.compositeOntoScreen();

        renderHoverHighlight();

        Gdx.app.log("GameScreen", "FPS: " + Gdx.graphics.getFramesPerSecond()
                + ", Delta: " + String.format("%.4f", deltaTime)
                + ", Chunks: " + visibleChunks.size
                + ", Grounded: " + player.isGrounded()
                + ", Hover: (" + hoveredTileX + "," + hoveredTileY + ")"
                + ", Selected: " + selectedPlaceTile.displayName);
    }

    /** Runs the player's physics in fixed-size steps, decoupled from the render framerate. */
    private void runPhysicsSteps() {
        float moveDirection = readMoveDirection();
        int steps = fixedTimestep.beginFrame(deltaTime);
        for (int i = 0; i < steps; i++) {
            player.update(FixedTimestep.FIXED_DT, chunkManager, moveDirection, jumpRequested);
            jumpRequested = false; // buffered jump is consumed by the first step it reaches
        }
    }

    private float readMoveDirection() {
        float direction = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direction -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direction += 1f;
        }
        return direction;
    }

    /** Points the player (and, later, the flashlight) toward the mouse cursor. */
    private void updatePlayerAim() {
        float shoulderX = player.getCenterX();
        float shoulderY = player.position.y + Player.HEIGHT * 0.75f;
        float angle = MathUtils.atan2(mouseWorldY - shoulderY, mouseWorldX - shoulderX);
        player.setAimAngle(angle);
        player.setFacingRight(mouseWorldX >= shoulderX);
    }

    /** Smoothly lerps the camera toward the player, biased slightly toward where they're aiming. */
    private void updateCameraFollow(float delta) {
        float lookAheadX = MathUtils.cos(player.getAimAngle()) * CAMERA_LOOK_AHEAD;
        float lookAheadY = MathUtils.sin(player.getAimAngle()) * CAMERA_LOOK_AHEAD;
        float targetX = player.getCenterX() + lookAheadX;
        float targetY = player.getCenterY() + lookAheadY;

        float alpha = MathUtils.clamp(CAMERA_SMOOTHING * delta, 0f, 1f);
        camera.position.x += (targetX - camera.position.x) * alpha;
        camera.position.y += (targetY - camera.position.y) * alpha;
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

    private void renderPlayer() {
        batch.setColor(PLAYER_COLOR);
        batch.draw(whitePixel, player.position.x, player.position.y, Player.WIDTH, Player.HEIGHT);
    }

    private void renderHoverHighlight() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(hoveredTileX * ChunkManager.TILE_SIZE, hoveredTileY * ChunkManager.TILE_SIZE,
                ChunkManager.TILE_SIZE, ChunkManager.TILE_SIZE);
        shapeRenderer.end();
    }

    private void handleInput() {
        updateHoveredTile();

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.W)
                || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            jumpRequested = true;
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

    /** Converts the current mouse screen position into world and world-tile coordinates. */
    private void updateHoveredTile() {
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        camera.unproject(touchPoint);
        mouseWorldX = touchPoint.x;
        mouseWorldY = touchPoint.y;
        hoveredTileX = MathUtils.floor(mouseWorldX / ChunkManager.TILE_SIZE);
        hoveredTileY = MathUtils.floor(mouseWorldY / ChunkManager.TILE_SIZE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        lighting.resize(width, height);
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
        if (lighting != null) lighting.dispose();
    }
}
