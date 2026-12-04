package leveleditor;

public class LevelObject {
    public final AssetType type;
    public final int gridW, gridH; //cell width and height of an object
    public int gridX, gridY;
    public boolean hasMoved; //set by physics/renderer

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
