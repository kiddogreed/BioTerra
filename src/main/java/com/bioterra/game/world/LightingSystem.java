package com.bioterra.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.bioterra.game.entities.Player;

/**
 * Builds a low-resolution "lightmap" each frame (near-black ambient plus
 * additive radial lights and a ray-occluded flashlight cone) and
 * composites it multiplicatively over the already-rendered scene, so
 * unlit areas stay dark and lit areas are punched through cleanly.
 */
public class LightingSystem implements Disposable {
    private static final Color AMBIENT_COLOR = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final int LIGHT_SPRITE_SIZE = 128;
    // Lower-resolution FBO: cheaper to fill and naturally softens light edges.
    private static final float LIGHTMAP_SCALE = 0.5f;

    private static final int FLASHLIGHT_RAY_COUNT = 24;
    private static final float FLASHLIGHT_HALF_ANGLE = 20f * MathUtils.degreesToRadians;
    private static final float FLASHLIGHT_RANGE = 260f;
    private static final float FLASHLIGHT_RAY_STEP = 6f;
    private static final Color FLASHLIGHT_COLOR = new Color(0.85f, 0.90f, 0.78f, 1f);

    private FrameBuffer lightFrameBuffer;
    private TextureRegion lightMapRegion;
    private Texture radialLightSprite;
    private int fboScreenWidth = -1;
    private int fboScreenHeight = -1;

    private final SpriteBatch lightBatch = new SpriteBatch();
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final OrthographicCamera screenCamera = new OrthographicCamera();

    /** Manually authored lights (torches, safe-room bulbs, emergency lights, muzzle flashes, ...). */
    private final Array<PointLight> lights = new Array<>();

    // Pooled lights generated from world tiles (e.g. bioluminescent spores), rebuilt from the
    // visible chunk set each frame and reused across frames to avoid per-frame allocation.
    private final Array<PointLight> environmentLightPool = new Array<>(false, 32);
    private int activeEnvironmentLights = 0;

    private final float[] flashlightHitDistances = new float[FLASHLIGHT_RAY_COUNT + 1];
    private float elapsedTime = 0f;

    public void create() {
        radialLightSprite = createRadialLightTexture(LIGHT_SPRITE_SIZE);
    }

    public void resize(int screenWidth, int screenHeight) {
        if (screenWidth == fboScreenWidth && screenHeight == fboScreenHeight) {
            return;
        }
        fboScreenWidth = screenWidth;
        fboScreenHeight = screenHeight;

        if (lightFrameBuffer != null) {
            lightFrameBuffer.dispose();
        }
        int fboWidth = Math.max(1, Math.round(screenWidth * LIGHTMAP_SCALE));
        int fboHeight = Math.max(1, Math.round(screenHeight * LIGHTMAP_SCALE));
        lightFrameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, fboWidth, fboHeight, false);
        lightFrameBuffer.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        // FBO color textures are bottom-left-origin; flip V so it composites right-side-up.
        lightMapRegion = new TextureRegion(lightFrameBuffer.getColorBufferTexture());
        lightMapRegion.flip(false, true);

        screenCamera.setToOrtho(false, screenWidth, screenHeight);
    }

    /** Manually authored lights the caller wants rendered every frame (torches, bulbs, etc.). */
    public Array<PointLight> getLights() {
        return lights;
    }

    public void update(float delta) {
        elapsedTime += delta;
    }

    /**
     * Rebuilds the pooled "environment" lights (currently: bioluminescent infected-soil tiles)
     * from the chunks visible this frame, reusing pooled instances to avoid allocation.
     */
    public void syncEnvironmentLights(Array<Chunk> visibleChunks) {
        activeEnvironmentLights = 0;
        for (Chunk chunk : visibleChunks) {
            for (int lx = 0; lx < Chunk.CHUNK_SIZE; lx++) {
                for (int ly = 0; ly < Chunk.CHUNK_SIZE; ly++) {
                    if (chunk.getForeground(lx, ly) != TileType.INFECTED_SOIL) {
                        continue;
                    }
                    float worldX = (chunk.chunkX * Chunk.CHUNK_SIZE + lx + 0.5f) * ChunkManager.TILE_SIZE;
                    float worldY = (chunk.chunkY * Chunk.CHUNK_SIZE + ly + 0.5f) * ChunkManager.TILE_SIZE;

                    PointLight light = obtainEnvironmentLight();
                    light.x = worldX;
                    light.y = worldY;
                    light.radius = 56f;
                    light.color.set(TileType.INFECTED_SOIL.color).lerp(Color.WHITE, 0.3f);
                    light.intensity = 0.8f;
                    light.flickers = true;
                    // Deterministic per-tile offset so spore lights don't pulse in unison.
                    light.flickerSeed = worldX * 0.37f + worldY * 0.91f;
                }
            }
        }
    }

    private PointLight obtainEnvironmentLight() {
        PointLight light;
        if (activeEnvironmentLights < environmentLightPool.size) {
            light = environmentLightPool.get(activeEnvironmentLights);
        } else {
            light = new PointLight();
            environmentLightPool.add(light);
        }
        activeEnvironmentLights++;
        return light;
    }

    /** Renders the ambient darkness, all point lights, and the flashlight cone into the lightmap FBO. */
    public void renderLightPass(OrthographicCamera worldCamera, ChunkManager chunkManager, Player player) {
        computeFlashlightCone(chunkManager, player);

        lightFrameBuffer.begin();
        Gdx.gl.glClearColor(AMBIENT_COLOR.r, AMBIENT_COLOR.g, AMBIENT_COLOR.b, AMBIENT_COLOR.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        lightBatch.setProjectionMatrix(worldCamera.combined);
        lightBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE); // additive
        lightBatch.begin();
        for (PointLight light : lights) {
            renderPointLight(light);
        }
        for (int i = 0; i < activeEnvironmentLights; i++) {
            renderPointLight(environmentLightPool.get(i));
        }
        lightBatch.end();

        renderFlashlightCone(worldCamera, player);

        lightFrameBuffer.end();
    }

    private void renderPointLight(PointLight light) {
        float flicker = light.flickers ? computeFlicker(light) : 1f;
        float alpha = MathUtils.clamp(light.intensity * flicker, 0f, 1f);
        lightBatch.setColor(light.color.r, light.color.g, light.color.b, alpha);
        float size = light.radius * 2f;
        lightBatch.draw(radialLightSprite, light.x - light.radius, light.y - light.radius, size, size);
    }

    private float computeFlicker(PointLight light) {
        float noise = MathUtils.sin(elapsedTime * 9f + light.flickerSeed) * 0.5f
                + MathUtils.sin(elapsedTime * 17f + light.flickerSeed * 1.7f) * 0.3f;
        return MathUtils.clamp(0.75f + noise * 0.25f, 0.35f, 1f);
    }

    /** Ray-marches a fan of samples across the cone to find how far the beam reaches before hitting an opaque tile. */
    private void computeFlashlightCone(ChunkManager chunkManager, Player player) {
        float shoulderX = player.getCenterX();
        float shoulderY = player.position.y + Player.HEIGHT * 0.75f;
        float aimAngle = player.getAimAngle();

        for (int i = 0; i <= FLASHLIGHT_RAY_COUNT; i++) {
            float t = (float) i / FLASHLIGHT_RAY_COUNT;
            float angle = aimAngle - FLASHLIGHT_HALF_ANGLE + t * (2f * FLASHLIGHT_HALF_ANGLE);
            flashlightHitDistances[i] = raycastDistance(chunkManager, shoulderX, shoulderY, angle);
        }
    }

    private float raycastDistance(ChunkManager chunkManager, float originX, float originY, float angle) {
        float dirX = MathUtils.cos(angle);
        float dirY = MathUtils.sin(angle);
        float travelled = 0f;
        while (travelled < FLASHLIGHT_RANGE) {
            float sampleX = originX + dirX * travelled;
            float sampleY = originY + dirY * travelled;
            int tileX = MathUtils.floor(sampleX / ChunkManager.TILE_SIZE);
            int tileY = MathUtils.floor(sampleY / ChunkManager.TILE_SIZE);
            if (chunkManager.isOpaque(tileX, tileY)) {
                return travelled;
            }
            travelled += FLASHLIGHT_RAY_STEP;
        }
        return FLASHLIGHT_RANGE;
    }

    /** Draws the cone as a triangle fan from the shoulder to the occlusion-clipped rim, bright at the origin, fading to the rim. */
    private void renderFlashlightCone(OrthographicCamera worldCamera, Player player) {
        float shoulderX = player.getCenterX();
        float shoulderY = player.position.y + Player.HEIGHT * 0.75f;
        float aimAngle = player.getAimAngle();

        Color center = new Color(FLASHLIGHT_COLOR.r, FLASHLIGHT_COLOR.g, FLASHLIGHT_COLOR.b, 0.9f);
        Color rim = new Color(FLASHLIGHT_COLOR.r, FLASHLIGHT_COLOR.g, FLASHLIGHT_COLOR.b, 0f);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE); // additive

        shapeRenderer.setProjectionMatrix(worldCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < FLASHLIGHT_RAY_COUNT; i++) {
            float t0 = (float) i / FLASHLIGHT_RAY_COUNT;
            float t1 = (float) (i + 1) / FLASHLIGHT_RAY_COUNT;
            float angle0 = aimAngle - FLASHLIGHT_HALF_ANGLE + t0 * (2f * FLASHLIGHT_HALF_ANGLE);
            float angle1 = aimAngle - FLASHLIGHT_HALF_ANGLE + t1 * (2f * FLASHLIGHT_HALF_ANGLE);

            float x1 = shoulderX + MathUtils.cos(angle0) * flashlightHitDistances[i];
            float y1 = shoulderY + MathUtils.sin(angle0) * flashlightHitDistances[i];
            float x2 = shoulderX + MathUtils.cos(angle1) * flashlightHitDistances[i + 1];
            float y2 = shoulderY + MathUtils.sin(angle1) * flashlightHitDistances[i + 1];

            shapeRenderer.triangle(shoulderX, shoulderY, x1, y1, x2, y2, center, rim, rim);
        }
        shapeRenderer.end();
    }

    /** Multiplies the lightmap over whatever has already been drawn to the screen this frame. */
    public void compositeOntoScreen() {
        lightBatch.setProjectionMatrix(screenCamera.combined);
        lightBatch.setBlendFunction(GL20.GL_DST_COLOR, GL20.GL_ZERO); // multiplicative
        lightBatch.begin();
        lightBatch.setColor(Color.WHITE);
        lightBatch.draw(lightMapRegion, 0, 0, screenCamera.viewportWidth, screenCamera.viewportHeight);
        lightBatch.end();
    }

    private Texture createRadialLightTexture(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float center = size / 2f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float dx = x - center;
                float dy = y - center;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / center;
                float alpha = MathUtils.clamp(1f - dist, 0f, 1f);
                alpha *= alpha; // soften the falloff curve
                pixmap.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, alpha));
            }
        }
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void dispose() {
        if (lightFrameBuffer != null) lightFrameBuffer.dispose();
        if (radialLightSprite != null) radialLightSprite.dispose();
        lightBatch.dispose();
        shapeRenderer.dispose();
    }
}
