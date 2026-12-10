package leveleditor;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.function.Consumer;

public class PopupIO extends Popup {
    private static final float loadW = 100;
    private static final int rows = 6, maxName = 24;
    private final Scene scene;
    private final Consumer<Scene> consumer;
    private final Runnable close;
    private final Array<String> levelNames = FileIO.list();
    private String levelName, helper;
    private int scroll;

    public PopupIO(Scene scene, Consumer<Scene> consumer, Runnable close) {
        super((scene == null ? 1+rows : 3)*(rowH+gap)+gap);
        this.scene = scene;
        this.consumer = consumer;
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
        } else {
            for (int i = 0; i < rows && scroll+i < levelNames.size; i++) {
                renderer.outline(x+gap, rowY(1+i), width-gap*2, rowH, 1, 0, 0, 0, 1);
                renderer.text(levelNames.get(scroll+i), x+gap, rowY(1+i), rowH);
                renderer.button("Load", x+width-gap-loadW, rowY(1+i), loadW, rowH);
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
                loadLevel(levelNames.get(scroll+i));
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
            levelName += character; //Everything else
        }
    }

    @Override
    public void scroll(int amount) {
        scroll = MathUtils.clamp(scroll+amount, 0, Math.max(0, levelNames.size-rows));
        //Scroll the level list
    }

    private void saveLevel() {
        scene.levelName = levelName.trim();
        try {
            FileIO.save(scene);
        } catch (Exception e) {
            System.out.println("Error" + e);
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
        consumer.accept(loaded);
    }
}
