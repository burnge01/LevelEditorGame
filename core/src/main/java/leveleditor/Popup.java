package leveleditor;

import com.badlogic.gdx.math.Vector2;

public abstract class Popup {
    protected final float x, y, height;
    public static final float width = 450, rowH = 50, gap = 10;

    protected Popup(float height) {
        this.height = height;
        x = (Renderer.viewportW-width)/2;
        y = (Renderer.viewportH-height)/2;
    }

    protected float rowY(int row) {
        return y+height-(gap+rowH)*(row+1);
    }

    public void draw(Renderer renderer) {
        renderer.rectangle(x, y, width, height, 1, 1, 1, 1);
        renderer.outline(x, y, width, height, 2, 0, 0, 0, 1);
    }

    public abstract void click(Vector2 mouse);

    public void keyTyped(char character) {}

    public void scroll(int amount) {}
}
