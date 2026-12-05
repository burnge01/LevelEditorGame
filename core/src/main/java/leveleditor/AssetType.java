package leveleditor;

import com.badlogic.gdx.graphics.Color;

public enum AssetType {
    //FIXME Color member is now obsolete and can be removed
    PLAYER("Player", Color.BLUE, true), OBSTACLE("Obstacle", Color.LIGHT_GRAY, true), HAZARD("Hazard", Color.RED, false), GOAL("Goal", Color.YELLOW, false);

    public final String label;
    public final Color color;
    public final boolean isSolid; //if other assets should or should not pass through it

    AssetType(String label, Color color, boolean isSolid) {
        this.label = label;
        this.color = color;
        this.isSolid = isSolid;
    }
}
