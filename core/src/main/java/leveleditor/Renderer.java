package leveleditor;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.viewport.*;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;

public class Renderer {
    public static final int viewportW = 1280, viewportH = 720; //window starts at 1280x720, but can be resized by the user
    public static final int cellSize = 25; //cell size, can set up mousewheel to dynamically resize if desired
    public static final int levelW = 200, levelH = 100; //natural size of the level (maybe let user choose this?)
    public static final int gridX = 30, gridY = 30, gridW = 960, gridH = 670;
    private final Vector2 mouse = new Vector2();
    private final Rectangle scissors = new Rectangle();

    public final OrthographicCamera camera = new OrthographicCamera();
    public final Viewport viewport = new FitViewport(viewportW, viewportH, camera);
    public final SpriteBatch batch = new SpriteBatch();
    public final Texture texture;
    public final Rectangle grid = new Rectangle(gridX, gridY, gridW, gridH);
    public float cameraX, cameraY;

    public Renderer() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGB565);
        pm.setColor(Color.WHITE);
        pm.fill();
        texture = new Texture(pm);
        pm.dispose();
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
        outline(gridX, gridY, gridW, gridH, 1, 0, 0, 0, 1);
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
        rectangle(originX, originY, scene.gridWidth*cellSize, scene.gridHeight*cellSize, 1, 1, 1, 1);

        batch.setColor(0.9f, 0.9f, 0.9f, 1);
        for (int row = 0; row <= scene.gridHeight; row++) {
            batch.draw(texture, originX, originY+row*cellSize, scene.gridWidth*cellSize, 1);
        }
        for (int col = 0; col <= scene.gridWidth; col++) {
            batch.draw(texture, originX+col*cellSize, originY, 1, scene.gridHeight*cellSize);
        }
        batch.setColor(Color.WHITE);
        //creates the grid pattern
    }

    public void drawObject(LevelObject asset) {
        Color color = asset.type.color;
        rectangle(toPosX(asset.gridX), toPosY(asset.gridY), asset.gridWidth*cellSize, asset.gridHeight*cellSize, color.r, color.g, color.b, 1);
    }

    public Vector2 window(int screenX, int screenY) {
        return viewport.unproject(mouse.set(screenX, screenY));
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public float toPosX(float cellX) {
        return gridX-cameraX+cellX*cellSize;
    }

    public float toPosY(float cellY) {
        return gridY-cameraY+cellY*cellSize;
    }

    public void dispose() {
        batch.dispose();
        texture.dispose();
    }
}
