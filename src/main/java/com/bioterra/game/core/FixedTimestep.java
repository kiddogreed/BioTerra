package com.bioterra.game.core;

/**
 * Decouples physics updates from the variable-length render frame by
 * accumulating elapsed time and reporting how many fixed-size steps
 * should run this frame, so collision/movement always advance in
 * consistent {@link #FIXED_DT} increments regardless of framerate.
 */
public class FixedTimestep {
    public static final float FIXED_DT = 1f / 60f;

    // Caps catch-up steps after a stall (e.g. window drag) to avoid a "spiral of death".
    private static final int MAX_STEPS_PER_FRAME = 5;

    private float accumulator = 0f;

    /** Call once per render frame with the (already clamped) frame delta. */
    public int beginFrame(float frameDelta) {
        accumulator += frameDelta;
        int steps = 0;
        while (accumulator >= FIXED_DT && steps < MAX_STEPS_PER_FRAME) {
            accumulator -= FIXED_DT;
            steps++;
        }
        return steps;
    }
}
