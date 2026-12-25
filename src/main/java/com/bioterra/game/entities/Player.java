package com.bioterra.game.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.bioterra.game.world.ChunkManager;

/**
 * The player-controlled character. Owns movement, gravity, jump
 * coyote-time/buffering, and separate-axis AABB collision against the
 * tile world. Aim direction is set by the caller each render frame
 * (see {@code GameScreen}) since it tracks the mouse continuously
 * rather than advancing with fixed-step physics.
 */
public class Player {
    public static final float WIDTH = 24f;
    public static final float HEIGHT = 52f;

    private static final float MOVE_SPEED = 220f; // pixels/second
    private static final float GRAVITY = 1400f; // pixels/second^2
    private static final float MAX_FALL_SPEED = 900f; // pixels/second
    private static final float JUMP_VELOCITY = 520f; // pixels/second
    private static final float COYOTE_TIME = 0.1f; // seconds
    private static final float JUMP_BUFFER_TIME = 0.1f; // seconds

    // Shrinks collision probes slightly so an AABB flush against a tile edge
    // isn't misread as overlapping the next tile over (prevents seam snagging).
    private static final float COLLISION_EPSILON = 0.01f;

    public final Vector2 position = new Vector2();
    public final Vector2 velocity = new Vector2();

    private boolean grounded;
    private float coyoteTimer;
    private float jumpBufferTimer;
    private float aimAngle;
    private boolean facingRight = true;

    public Player(float spawnX, float spawnY) {
        position.set(spawnX, spawnY);
    }

    /** Advances physics by exactly one {@code fixedDt} step. */
    public void update(float fixedDt, ChunkManager chunkManager, float moveDirection, boolean jumpPressed) {
        velocity.x = moveDirection * MOVE_SPEED;

        velocity.y -= GRAVITY * fixedDt;
        if (velocity.y < -MAX_FALL_SPEED) {
            velocity.y = -MAX_FALL_SPEED;
        }

        coyoteTimer = grounded ? COYOTE_TIME : Math.max(0f, coyoteTimer - fixedDt);
        jumpBufferTimer = jumpPressed ? JUMP_BUFFER_TIME : Math.max(0f, jumpBufferTimer - fixedDt);

        if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
            velocity.y = JUMP_VELOCITY;
            jumpBufferTimer = 0f;
            coyoteTimer = 0f;
            grounded = false;
        }

        moveAndCollideX(velocity.x * fixedDt, chunkManager);
        moveAndCollideY(velocity.y * fixedDt, chunkManager);
    }

    private boolean overlapsSolid(ChunkManager chunkManager, float x, float y) {
        int minTileX = MathUtils.floor(x / ChunkManager.TILE_SIZE);
        int maxTileX = MathUtils.floor((x + WIDTH - COLLISION_EPSILON) / ChunkManager.TILE_SIZE);
        int minTileY = MathUtils.floor(y / ChunkManager.TILE_SIZE);
        int maxTileY = MathUtils.floor((y + HEIGHT - COLLISION_EPSILON) / ChunkManager.TILE_SIZE);

        for (int tx = minTileX; tx <= maxTileX; tx++) {
            for (int ty = minTileY; ty <= maxTileY; ty++) {
                if (chunkManager.isSolid(tx, ty)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void moveAndCollideX(float dx, ChunkManager chunkManager) {
        if (dx == 0f) {
            return;
        }
        float newX = position.x + dx;
        if (!overlapsSolid(chunkManager, newX, position.y)) {
            position.x = newX;
            return;
        }
        if (dx > 0f) {
            int tileX = MathUtils.floor((newX + WIDTH - COLLISION_EPSILON) / ChunkManager.TILE_SIZE);
            position.x = tileX * ChunkManager.TILE_SIZE - WIDTH;
        } else {
            int tileX = MathUtils.floor(newX / ChunkManager.TILE_SIZE) + 1;
            position.x = tileX * ChunkManager.TILE_SIZE;
        }
        velocity.x = 0f;
    }

    private void moveAndCollideY(float dy, ChunkManager chunkManager) {
        float newY = position.y + dy;
        if (!overlapsSolid(chunkManager, position.x, newY)) {
            position.y = newY;
            grounded = false;
            return;
        }
        if (dy < 0f) {
            int tileY = MathUtils.floor(newY / ChunkManager.TILE_SIZE) + 1;
            position.y = tileY * ChunkManager.TILE_SIZE;
            grounded = true;
        } else if (dy > 0f) {
            int tileY = MathUtils.floor((newY + HEIGHT - COLLISION_EPSILON) / ChunkManager.TILE_SIZE);
            position.y = tileY * ChunkManager.TILE_SIZE - HEIGHT;
        }
        velocity.y = 0f;
    }

    public float getCenterX() {
        return position.x + WIDTH / 2f;
    }

    public float getCenterY() {
        return position.y + HEIGHT / 2f;
    }

    public boolean isGrounded() {
        return grounded;
    }

    public float getAimAngle() {
        return aimAngle;
    }

    public void setAimAngle(float aimAngle) {
        this.aimAngle = aimAngle;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }
}
