package leveleditor;

public class Physics {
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

    public void update(float delta) {
        //TODO - Move through a frame. Handle Physics, Collision, Restarts.
    }
}
