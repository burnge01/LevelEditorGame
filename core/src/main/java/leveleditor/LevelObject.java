package leveleditor;

public class LevelObject {
    public final AssetType type;
    public final int gridW, gridH; //cell width and height of an object
    public int gridX, gridY;
    public transient float posX, posY, velX, velY; //Player position and velocity
    public transient boolean onGround;
    public boolean hasMoved;

    //Save/Load implementation in FileIO.java requires the existence of a no-arg constructor for this class
    //The following constructor after this is recommended for regular developer-use
    public LevelObject() {
        this.type = AssetType.OBSTACLE;
        this.gridX = 0;
        this.gridY = 0;
        this.gridW = 5;
        this.gridH = 5;
    }

    public LevelObject(AssetType type, int gridX, int gridY, int width, int height) {
        this.type = type;
        this.gridX = gridX;
        this.gridY = gridY;
        this.gridW = width;
        this.gridH = height;
    }

    //Returns whether a given coordinate lies inside the object's area
    public boolean contains(int cellX, int cellY) {
        return (cellX >= gridX && cellX < gridX+gridW) && (cellY >= gridY && cellY < gridY+gridH);
    }
}
