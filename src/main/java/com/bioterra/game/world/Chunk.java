package com.bioterra.game.world;

/**
 * A fixed-size square region of the tile world.
 * Stores foreground tiles (solid/interactive) and background wall tiles
 * (non-solid backdrop, used for cave/bunker depth) as flat byte arrays
 * of {@link TileType} ordinals to keep memory and GC pressure low.
 */
public class Chunk {
    public static final int CHUNK_SIZE = 16;

    public final int chunkX;
    public final int chunkY;

    private final byte[] foregroundTiles = new byte[CHUNK_SIZE * CHUNK_SIZE];
    private final byte[] backgroundWalls = new byte[CHUNK_SIZE * CHUNK_SIZE];

    public Chunk(int chunkX, int chunkY) {
        this.chunkX = chunkX;
        this.chunkY = chunkY;
    }

    public TileType getForeground(int localX, int localY) {
        return TileType.fromOrdinal(foregroundTiles[index(localX, localY)] & 0xFF);
    }

    public void setForeground(int localX, int localY, TileType type) {
        foregroundTiles[index(localX, localY)] = (byte) type.ordinal();
    }

    public TileType getBackground(int localX, int localY) {
        return TileType.fromOrdinal(backgroundWalls[index(localX, localY)] & 0xFF);
    }

    public void setBackground(int localX, int localY, TileType type) {
        backgroundWalls[index(localX, localY)] = (byte) type.ordinal();
    }

    private int index(int localX, int localY) {
        return localY * CHUNK_SIZE + localX;
    }
}
