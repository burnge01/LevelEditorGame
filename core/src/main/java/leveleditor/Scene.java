package leveleditor;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    public final int gridW, gridH;
    public String levelName = "Level"; //Placeholder level name
    private final List<LevelObject> level = new ArrayList<>();

    //Save/Load implementation in EditorScreen.java requires the existence of a no-arg constructor for this class
    //The following constructor after this is recommended for regular developer-use
    public Scene(){
        this.gridW = 100;
        this.gridH = 100;
    }

    public Scene(int gridW, int gridH) {
        this.gridW = gridW;
        this.gridH = gridH;
    }

    public List<LevelObject> getObjects() {
        return level;
    }

    public void add(LevelObject object) {
        level.add(object);
    }

    //Returns whether a given set of X-Y coordinates falls within the bounds of the scene based on its width and height
    public boolean inBounds(int cellX, int cellY) {
        return (cellX >= 0 && cellX < gridW) && (cellY >= 0 && cellY < gridH);
    }

    //Returns an object (or null if none) that has a given set of coordinates inside its area
    public LevelObject getObjectAt(int cellX, int cellY) {
        for (int i = level.size()-1; i >= 0; i--) { //selects frontmost object
            if (level.get(i).contains(cellX, cellY)) {
                return level.get(i);
            }
        }
        return null;
    }

    public LevelObject getPlayer() {
        for (LevelObject object : level) {
            if (object.type == AssetType.PLAYER) {
                return object;
            }
        }
        return null;
    }
}
