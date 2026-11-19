package leveleditor;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    public final int gridWidth, gridHeight;
    private final List<LevelObject> level = new ArrayList<>();

    public Scene(int gridWidth, int gridHeight) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
    }

    public List<LevelObject> getObjects() {
        return level;
    }

    public void add(LevelObject object) {
        level.add(object);
    }

    public boolean inBounds(int cellX, int cellY) {
        return (cellX >= 0 && cellX < gridWidth) && (cellY >= 0 && cellY < gridHeight);
    }

    public LevelObject getObjectAt(int cellX, int cellY) {
        for (int i = level.size()-1; i >= 0; i--) { //selects frontmost object
            if (level.get(i).contains(cellX, cellY)) {
                return level.get(i);
            }
        }
        return null;
    }
}
