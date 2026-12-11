package leveleditor;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class PopupIO extends Popup {
    private static final float loadW = 100; //Width of the load button on each level tile in the load popup
    private static final int rows = 6, maxName = 24; //Number of levels visible (scroll to see more) and max characters per level name
    private final Scene scene; //The scene that is to be saved
    private final LevelEditorGame game; //To help with switching screens
    private final boolean mode; //Which mode to put it in, true = play
    private final Runnable close;
    private final Array<String> levelNames = FileIO.list();
    private String levelName, helper;
    private int scroll; //To scroll the level list

    public PopupIO(Scene scene, LevelEditorGame game, boolean mode, Runnable close) {
        super((scene == null ? 1+rows : 3)*(rowH+gap)+gap);
        this.scene = scene;
        this.game = game;
        this.mode = mode;
        this.close = close;
        if (scene == null) {
            helper = "Load Level";
        } else {
            levelName = scene.levelName;
            helper = "Save Level";
        }
    }

    @Override
    public void draw(Renderer renderer) {
        super.draw(renderer);
        renderer.label(helper, x, rowY(0), width-rowH-gap, rowH);
        renderer.button("X", x+width-rowH, rowY(0)+gap, rowH/2, rowH/2);
        if (scene != null) {
            renderer.outline(x+gap, rowY(1), width-gap*2, rowH, 1, 0, 0, 0, 1);
            if (levelName.isEmpty()) {
                renderer.label("[Level Name]", x+gap, rowY(1), width-gap*2, rowH);
            } else {
                renderer.label(levelName, x+gap, rowY(1), width-gap*2, rowH);
            }
            renderer.button("Save", x+gap, rowY(2), width-gap*2, rowH);
            //Save menu textbox and confirmation button
        } else {
            for (int i = 0; i < rows && scroll+i < levelNames.size; i++) {
                renderer.outline(x+gap, rowY(1+i), width-gap*2, rowH, 1, 0, 0, 0, 1);
                renderer.text(levelNames.get(scroll+i), x+gap, rowY(1+i), rowH);
                renderer.button("Load", x+width-gap-loadW, rowY(1+i), loadW, rowH);
                //Create each level for selection in the load popup
            }
        }
    }

    @Override
    public void click(Vector2 mouse) {
        if (Renderer.inside(mouse, x+width-rowH, rowY(0)+gap, rowH/2, rowH/2)) {
            close.run();
        } else if (scene != null && Renderer.inside(mouse, x+gap, rowY(2), width-gap*2, rowH)) {
            saveLevel();
        }
        for (int i = 0; scene == null && i < rows && scroll+i < levelNames.size; i++) {
            if (Renderer.inside(mouse, x+width-gap-loadW, rowY(1+i), loadW, rowH)) {
                loadLevel(levelNames.get(scroll+i)); //Adding the scrolled amount to the clicked row gets the index of the level
                return;
            }
        }
    }

    @Override
    public void keyTyped(char character) {
        if (scene == null) {
            return;
        }
        if (character == '\b') {
            levelName = levelName.substring(0, Math.max(0, levelName.length()-1)); //Backspace
        } else if ((Character.isLetterOrDigit(character) && levelName.length() < maxName)) {
            levelName += character; //Letters and digits
        }
    }

    @Override
    public void scroll(int amount) {
        scroll = MathUtils.clamp(scroll+amount, 0, Math.max(0, levelNames.size-rows));
        //Scroll the level list
    }

    private void saveLevel() {
        scene.levelName = levelName.trim(); //Remove unnecessary spaces on either side
        if (levelName.isEmpty()) {
            return;
            //No point in saving a level without a name (just makes '.json')
        }
        try {
            FileIO.save(scene);
        } catch (Exception e) {
            System.out.println("Error"+e);
            helper = "Error saving level";
        }
        close.run();
    }

    private void loadLevel(String levelName) {
        Scene loaded;
        try {
            loaded = FileIO.load(levelName);
        } catch (Exception e) {
            System.out.println("Error"+e);
            helper = "Error loading level";
            return;
            //If anything about the level is not correct
        }
        if (loaded == null) {
            helper = "Error loading level";
            return;
        }
        if (mode) {
            game.showPlay(loaded);
        } else {
            game.showEditor(loaded);
        }
    }
}
