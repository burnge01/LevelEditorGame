package leveleditor;

public class Physics {
    private static final float tickLength = 1f/120;
    private static final float moveSpeed = 8, jumpSpeed = 18, gravity = 45, maxFall = 20;

    public boolean complete; //Player reaches the goal
    private final Scene scene;

    public Physics(Scene scene) {
        this.scene = scene;
        restart();
    }

    public void restart() {
        for (LevelObject asset : scene.getObjects()) {
            if (asset.type == AssetType.PLAYER) {
                asset.posX = asset.gridX;
                asset.posY = asset.gridY;
                asset.velX = 0;
                asset.velY = 0;
                asset.onGround = false;
                //Move player back to their starting position
            }
        }
    }

    public void moveFrame(float delta) {
        //TODO - Move through a frame. Handle Physics, Collision, Restarts.
    }

    public void move(LevelObject o) {
        //TODO - Move a singular object (should just be a player asset unless we add anything else that moves)
    }
}
