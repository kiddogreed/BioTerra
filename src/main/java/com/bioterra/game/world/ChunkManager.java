package com.bioterra.game.world;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.LongMap;

/**
 * Owns all loaded {@link Chunk}s, generates new ones on demand as the
 * camera (or player, in later phases) explores the world, and answers
 * tile queries/edits in world-tile coordinates.
 */
public class ChunkManager {
    /** Pixel size of a single tile; world-space units are pixels. */
    public static final float TILE_SIZE = 32f;

    // LongMap avoids boxing the chunk key (unlike HashMap<Long, Chunk>).
    private final LongMap<Chunk> chunks = new LongMap<>();

    // Reused every call to getVisibleChunks() to avoid per-frame allocation.
    private final Array<Chunk> visibleChunksCache = new Array<>(false, 64);

    private static long key(int chunkX, int chunkY) {
        return ((long) chunkX << 32) | (chunkY & 0xFFFFFFFFL);
    }

    public Chunk getOrCreateChunk(int chunkX, int chunkY) {
        long k = key(chunkX, chunkY);
        Chunk chunk = chunks.get(k);
        if (chunk == null) {
            chunk = generateChunk(chunkX, chunkY);
            chunks.put(k, chunk);
        }
        return chunk;
    }

    private Chunk generateChunk(int chunkX, int chunkY) {
        Chunk chunk = new Chunk(chunkX, chunkY);
        for (int lx = 0; lx < Chunk.CHUNK_SIZE; lx++) {
            int worldTileX = chunkX * Chunk.CHUNK_SIZE + lx;
            for (int ly = 0; ly < Chunk.CHUNK_SIZE; ly++) {
                int worldTileY = chunkY * Chunk.CHUNK_SIZE + ly;
                chunk.setForeground(lx, ly, generateTile(worldTileX, worldTileY));
                chunk.setBackground(lx, ly, generateBackgroundWall(worldTileY));
            }
        }
        return chunk;
    }

    /**
     * Deterministic placeholder world generator for Phase 1 testing:
     * open sky above tile row 0, a solid surface layer, and a sprinkling
     * of stone/infected-soil pockets underground. Real procedural/
     * pre-authored generation arrives in Phase 7.
     */
    private TileType generateTile(int worldTileX, int worldTileY) {
        if (worldTileY > 0) {
            return TileType.EMPTY;
        }
        if (worldTileY == 0) {
            return TileType.DIRT;
        }
        int hash = hash(worldTileX, worldTileY);
        if (worldTileY < -2 && hash % 37 == 0) {
            return TileType.INFECTED_SOIL;
        }
        if (hash % 11 == 0) {
            return TileType.STONE;
        }
        return TileType.DIRT;
    }

    /** Cheap, deterministic integer hash so regenerating a chunk is stable. */
    private int hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        return Math.abs(h ^ (h >> 16));
    }

    /** Underground tiles get a dirt backdrop so broken-open caves reveal depth instead of the title-screen clear color. */
    private TileType generateBackgroundWall(int worldTileY) {
        return worldTileY <= 0 ? TileType.DIRT : TileType.EMPTY;
    }

    private static int worldToChunk(int worldTile) {
        return Math.floorDiv(worldTile, Chunk.CHUNK_SIZE);
    }

    private static int worldToLocal(int worldTile) {
        return Math.floorMod(worldTile, Chunk.CHUNK_SIZE);
    }

    public TileType getTileType(int worldTileX, int worldTileY) {
        Chunk chunk = getOrCreateChunk(worldToChunk(worldTileX), worldToChunk(worldTileY));
        return chunk.getForeground(worldToLocal(worldTileX), worldToLocal(worldTileY));
    }

    /** Used by entity collision (Phase 2+) to test a single tile for solidity. */
    public boolean isSolid(int worldTileX, int worldTileY) {
        return getTileType(worldTileX, worldTileY).solid;
    }

    /** Used by the lighting system (Phase 3+) to test whether a tile blocks light/sight. */
    public boolean isOpaque(int worldTileX, int worldTileY) {
        return getTileType(worldTileX, worldTileY).opaque;
    }

    /** Returns false (no-op) if the tile is indestructible and the edit would clear it. */
    public boolean setTileType(int worldTileX, int worldTileY, TileType type) {
        int localX = worldToLocal(worldTileX);
        int localY = worldToLocal(worldTileY);
        Chunk chunk = getOrCreateChunk(worldToChunk(worldTileX), worldToChunk(worldTileY));
        TileType current = chunk.getForeground(localX, localY);
        if (current.isIndestructible() && type == TileType.EMPTY) {
            return false;
        }
        chunk.setForeground(localX, localY, type);
        return true;
    }

    public boolean breakTile(int worldTileX, int worldTileY) {
        return setTileType(worldTileX, worldTileY, TileType.EMPTY);
    }

    public boolean placeTile(int worldTileX, int worldTileY, TileType type) {
        return setTileType(worldTileX, worldTileY, type);
    }

    /**
     * Returns every chunk overlapping the camera's current view, generating
     * any not yet loaded. Chunks outside this range are simply skipped by
     * the renderer (culling) rather than evicted from memory.
     */
    public Array<Chunk> getVisibleChunks(OrthographicCamera camera) {
        visibleChunksCache.clear();

        float halfW = camera.viewportWidth * camera.zoom / 2f;
        float halfH = camera.viewportHeight * camera.zoom / 2f;

        int minTileX = MathUtils.floor((camera.position.x - halfW) / TILE_SIZE);
        int maxTileX = MathUtils.floor((camera.position.x + halfW) / TILE_SIZE);
        int minTileY = MathUtils.floor((camera.position.y - halfH) / TILE_SIZE);
        int maxTileY = MathUtils.floor((camera.position.y + halfH) / TILE_SIZE);

        int minChunkX = worldToChunk(minTileX);
        int maxChunkX = worldToChunk(maxTileX);
        int minChunkY = worldToChunk(minTileY);
        int maxChunkY = worldToChunk(maxTileY);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cy = minChunkY; cy <= maxChunkY; cy++) {
                visibleChunksCache.add(getOrCreateChunk(cx, cy));
            }
        }
        return visibleChunksCache;
    }
}
