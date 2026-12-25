package com.bioterra.game.world;

import com.badlogic.gdx.graphics.Color;

/**
 * Defines all placeable/breakable tile types in the world.
 * Each tile carries the properties needed for collision (Phase 2),
 * lighting occlusion (Phase 3), and drops (Phase 4+).
 *
 * The enum ordinal is persisted (as a byte) inside {@link Chunk}, so new
 * tile types must always be appended at the end to avoid corrupting data.
 */
public enum TileType {
    EMPTY(0, "Empty", false, false, 0f, -1, new Color(0f, 0f, 0f, 0f)),
    DIRT(1, "Dirt", true, true, 1.0f, 100, new Color(0.45f, 0.30f, 0.18f, 1f)),
    STONE(2, "Stone", true, true, 2.0f, 101, new Color(0.55f, 0.55f, 0.58f, 1f)),
    STEEL(3, "Steel Barricade", true, true, Float.POSITIVE_INFINITY, -1, new Color(0.65f, 0.68f, 0.72f, 1f)),
    INFECTED_SOIL(4, "Infected Soil", true, true, 1.2f, 102, new Color(0.35f, 0.20f, 0.40f, 1f));

    /** Stable numeric id, distinct from ordinal, for future save-file compatibility. */
    public final int id;
    public final String displayName;
    public final boolean solid;
    public final boolean opaque;
    public final float hardness;
    public final int dropItemId;
    public final Color color;

    TileType(int id, String displayName, boolean solid, boolean opaque, float hardness, int dropItemId, Color color) {
        this.id = id;
        this.displayName = displayName;
        this.solid = solid;
        this.opaque = opaque;
        this.hardness = hardness;
        this.dropItemId = dropItemId;
        this.color = color;
    }

    public boolean isIndestructible() {
        return Float.isInfinite(hardness);
    }

    private static final TileType[] VALUES = values();

    public static TileType fromOrdinal(int ordinal) {
        return VALUES[ordinal];
    }
}
