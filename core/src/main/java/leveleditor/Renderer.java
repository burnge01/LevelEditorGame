package leveleditor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class Renderer {
    public static final int viewportW = 1280, viewportH = 720; //window starts at 1280x720, but can be resized by the user
    public static final int cellSize = 25; //cell size, can set up mousewheel to dynamically resize if desired
    public static final int levelW = 200, levelH = 100; //natural size of the level (maybe let user choose this?)
    public static final int gridX = 30, gridY = 30, gridW = 960, gridH = 670;
    private static final float fontScale = 1f;
    public final OrthographicCamera camera = new OrthographicCamera();
    public final Viewport viewport = new FitViewport(viewportW, viewportH, camera);
    public final SpriteBatch batch = new SpriteBatch();
    public final Texture texture;
    public final BitmapFont font = new BitmapFont();
    public final Rectangle grid = new Rectangle(gridX, gridY, gridW, gridH);
    public float cameraX, cameraY;

    private final Vector2 mouse = new Vector2();
    private final Rectangle scissors = new Rectangle();
    private final GlyphLayout layout = new GlyphLayout();

    public Renderer() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGB565);
        pm.setColor(Color.WHITE);
        pm.fill();
        texture = new Texture(pm);
        pm.dispose();
        font.setColor(Color.BLACK);
        font.getData().setScale(fontScale);
    }

    public void begin() {
        batch.begin();
    }

    public void end() {
        batch.end();
    }

    public void beginPane() {
        batch.flush();
        viewport.calculateScissors(batch.getTransformMatrix(), grid, scissors);
        ScissorStack.pushScissors(scissors);
    }

    public void endPane() {
        batch.flush();
        ScissorStack.popScissors(); //prevents the buttons from being cut off
        outline(grid.x, grid.y, grid.width, grid.height, 1, 0, 0, 0, 1);
    }

    public void setPlayPane(boolean play) {
        if (play) {
            grid.set(gridX, 30, 1220, 670);
        } else {
            grid.set(gridX, gridY, gridW, gridH);
        }
    }

    public void rectangle(float x, float y, float width, float height, float r, float g, float b, float alpha) {
        batch.setColor(r, g, b, alpha);
        batch.draw(texture, x, y, width, height);
    }

    public void outline(float x, float y, float width, float height, float thick, float r, float g, float b, float alpha) {
        rectangle(x-thick, y, thick, height, r, g, b, alpha);
        rectangle(x+width, y, thick, height, r, g, b, alpha);
        rectangle(x-thick, y-thick, width+thick*2, thick, r, g, b, alpha);
        rectangle(x-thick, y+height, width+thick*2, thick, r, g, b, alpha);
    }

    public void drawGrid(Scene scene) {
        float originX = toPosX(0), originY = toPosY(0);
        rectangle(originX, originY, scene.gridW*cellSize, scene.gridH*cellSize, 1, 1, 1, 1);

        batch.setColor(0.9f, 0.9f, 0.9f, 1);
        for (int row = 0; row <= scene.gridH; row++) {
            batch.draw(texture, originX, originY+row*cellSize, scene.gridW*cellSize, 1);
        }
        for (int col = 0; col <= scene.gridW; col++) {
            batch.draw(texture, originX+col*cellSize, originY, 1, scene.gridH*cellSize);
        }
        batch.setColor(Color.WHITE);
        //creates the grid pattern
    }

    public void drawObject(LevelObject asset) {
        Color color = asset.type.color;
        rectangle(toPosX(asset.gridX), toPosY(asset.gridY), asset.gridW*cellSize, asset.gridH*cellSize, color.r, color.g, color.b, 1);
    }

    public void button(String text, float x, float y, float width, float height) {
        rectangle(x, y, width, height, 0.85f, 0.85f, 0.85f, 1);
        outline(x, y, width, height, 1, 0, 0, 0, 1);
        label(text, x, y, width, height);
    }

    public void label(String text, float x, float y, float width, float height) {
        layout.setText(font, text);
        font.draw(batch, layout, x+(width-layout.width)/2, y+(height+layout.height)/2);
    }

    public void label(String text, float x, float y, float width, float height, float scale) {
        font.getData().setScale(scale);
        label(text, x, y, width, height);
        font.getData().setScale(fontScale);
    }

    public static boolean inside(Vector2 point, float x, float y, float width, float height) {
        return point.x >= x && point.x <= x+width && point.y >= y && point.y <= y+height;
    }

    public Vector2 window(int screenX, int screenY) {
        return viewport.unproject(mouse.set(screenX, screenY));
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public float toPosX(float cellX) {
        return grid.x-cameraX+cellX*cellSize;
    }

    public float toPosY(float cellY) {
        return grid.y-cameraY+cellY*cellSize;
    }

    public void dispose() {
        batch.dispose();
        texture.dispose();
        font.dispose();
    }
}
