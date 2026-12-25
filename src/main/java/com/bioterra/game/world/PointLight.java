package com.bioterra.game.world;

import com.badlogic.gdx.graphics.Color;

/**
 * A simple radial light source rendered additively into the lightmap:
 * torches, safe-room bulbs, bioluminescent infected spores, muzzle
 * flashes, etc. Mutable so a pooled instance can be repositioned/reused
 * frame to frame without allocating.
 */
public class PointLight {
    public float x;
    public float y;
    public float radius;
    public final Color color = new Color();
    public float intensity = 1f;

    /** If true, {@code intensity} is modulated by a sine-noise flicker each frame. */
    public boolean flickers;
    /** Per-light phase offset so multiple flickering lights don't pulse in sync. */
    public float flickerSeed;

    public PointLight() {
    }

    public PointLight(float x, float y, float radius, Color color) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.color.set(color);
    }
}
