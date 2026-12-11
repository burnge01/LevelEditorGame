package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.MathUtils;

public class Physics {
    // Movement & physics constants (in grid cells per second)
    private static final float MOVE_SPEED = 10.0f;
    private static final float GROUND_ACCEL = 65.0f;
    private static final float AIR_ACCEL = 40.0f;
    private static final float GROUND_FRICTION = 75.0f;
    private static final float AIR_FRICTION = 20.0f;

    private static final float GRAVITY = 38.0f;
    private static final float JUMP_VELOCITY = 16.5f;      // ~3.58 cells max jump height
    private static final float JUMP_CUT_MULTIPLIER = 2.2f; // Extra gravity when jump key is released early
    private static final float MAX_FALL_SPEED = 24.0f;

    private static final float COYOTE_TIME = 0.08f;        // Grace period to jump after walking off a ledge
    private static final float MAX_DELTA = 0.05f;          // Prevents tunneling on frame spikes
    private static final float STOP_EPSILON = 0.05f;       // Snaps velX to 0 so PlayScreen triggers IDLE

    // Player hitbox insets in grid cells (24x24 sprite: 4px left/right, 6px top, 0px bottom)
    private static final float PAD_LEFT = 4f / 24f;
    private static final float PAD_RIGHT = 4f / 24f;
    private static final float PAD_TOP = 6f / 24f;
    private static final float PAD_BOTTOM = 0f;

    public boolean complete; // Player reaches the goal
    private final Scene scene;

    private float frameDelta;
    private float coyoteTimer;
    private boolean restartedThisFrame;

    public Physics(Scene scene) {
        this.scene = scene;
        restart();
    }

    public void restart() {
        complete = false;
        coyoteTimer = 0f;
        for (LevelObject asset : scene.getObjects()) {
            if (asset.type == AssetType.PLAYER) {
                asset.posX = asset.gridX;
                asset.posY = asset.gridY;
                asset.velX = 0;
                asset.velY = 0;
                asset.onGround = false;
            }
        }
    }

    public void moveFrame(float delta) {
        if (complete) return;

        if (Gdx.input.isKeyJustPressed(Keys.R)) {
            restart();
            return;
        }

        frameDelta = Math.min(delta, MAX_DELTA);
        restartedThisFrame = false;

        for (LevelObject asset : scene.getObjects()) {
            if (asset.type == AssetType.PLAYER) {
                move(asset);
                if (restartedThisFrame || complete) {
                    return;
                }
            }
        }
    }

    public void move(LevelObject o) {
        float dt = frameDelta > 0 ? frameDelta : Math.min(Gdx.graphics.getDeltaTime(), MAX_DELTA);

        float padL = o.type == AssetType.PLAYER ? PAD_LEFT : 0f;
        float padR = o.type == AssetType.PLAYER ? PAD_RIGHT : 0f;
        float padT = o.type == AssetType.PLAYER ? PAD_TOP : 0f;
        float padB = o.type == AssetType.PLAYER ? PAD_BOTTOM : 0f;

        float hitW = o.gridW - padL - padR;
        float hitH = o.gridH - padB - padT;

        // --- 1. Horizontal Input & Acceleration ---
        int moveDir = 0;
        if (Gdx.input.isKeyPressed(Keys.A) || Gdx.input.isKeyPressed(Keys.LEFT)) moveDir -= 1;
        if (Gdx.input.isKeyPressed(Keys.D) || Gdx.input.isKeyPressed(Keys.RIGHT)) moveDir += 1;

        float accel = o.onGround ? GROUND_ACCEL : AIR_ACCEL;
        float friction = o.onGround ? GROUND_FRICTION : AIR_FRICTION;

        if (moveDir != 0) {
            o.velX += moveDir * accel * dt;
            o.velX = MathUtils.clamp(o.velX, -MOVE_SPEED, MOVE_SPEED);
        } else {
            if (Math.abs(o.velX) <= friction * dt || Math.abs(o.velX) < STOP_EPSILON) {
                o.velX = 0;
            } else {
                o.velX -= Math.signum(o.velX) * friction * dt;
            }
        }

        // --- 2. Coyote Time & Jumping ---
        if (o.onGround) {
            coyoteTimer = COYOTE_TIME;
        } else {
            coyoteTimer = Math.max(0f, coyoteTimer - dt);
        }

        boolean jumpHeld = Gdx.input.isKeyPressed(Keys.W)
            || Gdx.input.isKeyPressed(Keys.UP)
            || Gdx.input.isKeyPressed(Keys.SPACE);
        boolean jumpJustPressed = Gdx.input.isKeyJustPressed(Keys.W)
            || Gdx.input.isKeyJustPressed(Keys.UP)
            || Gdx.input.isKeyJustPressed(Keys.SPACE);

        if (jumpJustPressed && coyoteTimer > 0f) {
            o.velY = JUMP_VELOCITY;
            o.onGround = false;
            coyoteTimer = 0f;
        }

        // --- 3. Gravity (with variable jump height) ---
        float gravity = GRAVITY;
        if (o.velY > 0 && !jumpHeld) {
            gravity *= JUMP_CUT_MULTIPLIER;
        }
        o.velY = Math.max(o.velY - gravity * dt, -MAX_FALL_SPEED);

        // --- 4. Move & Resolve X Collisions ---
        o.posX += o.velX * dt;
        for (LevelObject other : scene.getObjects()) {
            if (other == o || !other.type.isSolid) continue;
            float ox = getX(other);
            float oy = getY(other);
            if (overlaps(o.posX + padL, o.posY + padB, hitW, hitH, ox, oy, other.gridW, other.gridH)) {
                if (o.velX > 0) {
                    o.posX = ox - o.gridW + padR;
                } else if (o.velX < 0) {
                    o.posX = ox + other.gridW - padL;
                }
                o.velX = 0;
            }
        }

        // Keep player hitbox inside horizontal level bounds
        if (o.posX + padL < 0) {
            o.posX = -padL;
            o.velX = 0;
        } else if (o.posX + o.gridW - padR > scene.gridW) {
            o.posX = scene.gridW - o.gridW + padR;
            o.velX = 0;
        }

        // --- 5. Move & Resolve Y Collisions ---
        o.posY += o.velY * dt;
        o.onGround = false;

        for (LevelObject other : scene.getObjects()) {
            if (other == o || !other.type.isSolid) continue;
            float ox = getX(other);
            float oy = getY(other);
            if (overlaps(o.posX + padL, o.posY + padB, hitW, hitH, ox, oy, other.gridW, other.gridH)) {
                if (o.velY > 0) {
                    o.posY = oy - o.gridH + padT;
                    o.velY = 0;
                } else if (o.velY < 0) {
                    o.posY = oy + other.gridH - padB;
                    o.velY = 0;
                    o.onGround = true;
                }
            }
        }

        // Clamp ceiling; restart if player falls below the bottom of the level
        if (o.posY + o.gridH - padT > scene.gridH) {
            o.posY = scene.gridH - o.gridH + padT;
            if (o.velY > 0) o.velY = 0;
        } else if (o.posY + o.gridH - padT < 0) {
            restart();
            restartedThisFrame = true;
            return;
        }

        // --- 6. Hazards & Goal ---
        for (LevelObject other : scene.getObjects()) {
            if (other == o || other.type.isSolid) continue;
            float ox = getX(other);
            float oy = getY(other);
            if (overlaps(o.posX + padL, o.posY + padB, hitW, hitH, ox, oy, other.gridW, other.gridH)) {
                if (other.type == AssetType.HAZARD) {
                    restart();
                    restartedThisFrame = true;
                    return;
                } else if (other.type == AssetType.GOAL) {
                    complete = true;
                    return;
                }
            }
        }
    }

    private static float getX(LevelObject obj) {
        return obj.type == AssetType.PLAYER ? obj.posX : obj.gridX;
    }

    private static float getY(LevelObject obj) {
        return obj.type == AssetType.PLAYER ? obj.posY : obj.gridY;
    }

    private static final float COLLISION_EPS = 1e-4f;

    private static boolean overlaps(float x1, float y1, float w1, float h1,
                                    float x2, float y2, float w2, float h2) {
        return x1 + COLLISION_EPS < x2 + w2 && x1 + w1 - COLLISION_EPS > x2
            && y1 + COLLISION_EPS < y2 + h2 && y1 + h1 - COLLISION_EPS > y2;
    }
}
