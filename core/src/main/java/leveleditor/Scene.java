package leveleditor;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    public final int gridW, gridH;
    private final List<LevelObject> level = new ArrayList<>();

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

    public boolean inBounds(int cellX, int cellY) {
        return (cellX >= 0 && cellX < gridW) && (cellY >= 0 && cellY < gridH);
    }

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
