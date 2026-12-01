package leveleditor;

import com.badlogic.gdx.math.Vector2;

public class PopupMenu extends Popup {
    private final String title;
    private final String[] labels;
    private final Runnable[] actions;
    private int first = 0;

    public PopupMenu(String title, String[] labels, Runnable[] actions) {
        super((labels.length+(title == null ? 0 : 1))*(rowH+gap)+gap);
        this.title = title;
        this.labels = labels;
        this.actions = actions;
        if (title != null) {
            first = 1;
        }
    }

    @Override
    public void draw(Renderer renderer) {
        super.draw(renderer);
        if (title != null) {
            renderer.label(title, x, rowY(0), width, rowH);
        }
        for (int i = 0; i < labels.length; i++) {
            renderer.button(labels[i], x+gap, rowY(first+i), width-gap*2, rowH);
        }
    }

    @Override
    public void click(Vector2 mouse) {
        for (int i = 0; i < labels.length; i++) {
            if (Renderer.inside(mouse, x+gap, rowY(first+i), width-gap*2, rowH)) {
                actions[i].run();
                return;
            }
        }
    }
}
