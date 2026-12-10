package leveleditor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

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

    private Map<String, Sprite> GameSprites;
    private final Sprite MISSING_TEXTURE = new Sprite(new Texture("Sprites/MISSING_TEXTURE.png"));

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
        loadSprites();
    }

    //Load all of game's sprite assets at start of game
    private void loadSprites(){
        try {
            Map<String, Sprite> unsyncedTextures = new HashMap<>(); //Temporary storage for initial gathering of files

            //Gather image files
            unsyncedTextures.put("Brick", new Sprite(new Texture("Sprites/Brick.png")));
            unsyncedTextures.put("EditIcon", new Sprite(new Texture("Sprites/EditIcon.png")));
            unsyncedTextures.put("Goal", new Sprite(new Texture("Sprites/Goal.png")));
            unsyncedTextures.put("Hazard", new Sprite(new Texture("Sprites/Hazard.png")));
            unsyncedTextures.put("Player", new Sprite(new Texture("Sprites/Player_fr1.png")));
            unsyncedTextures.put("ExitIcon", new Sprite(new Texture("Sprites/ExitIcon.png")));
            unsyncedTextures.put("PlayIcon", new Sprite(new Texture("Sprites/PlayIcon.png")));
            unsyncedTextures.put("Title", new Sprite(new Texture("Sprites/Title.png")));


            GameSprites = Collections.synchronizedMap(unsyncedTextures); //Makes the Hashmap thread-safe

        } catch (Exception e){
            System.out.print("ERROR LOADING SPRITES:"+ e);
        }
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

    //Draw a sprite
    public void sprite(float x, float y, float scale, String imageName){
        if (GameSprites.containsKey(imageName) && imageName != null) {
            Sprite image = GameSprites.get(imageName); //Obtain sprite from dictionary
            //Draw sprite
            image.setPosition(x,y);
            image.setScale(scale, scale);
            image.draw(batch);
        } else {
            //Draw missing texture placeholder if desired sprite not found
            MISSING_TEXTURE.setPosition(x,y);
            MISSING_TEXTURE.setScale(scale, scale);
            batch.draw(MISSING_TEXTURE, x, y);
        }
    }

    //Draw a rectangle
    public void rectangle(float x, float y, float width, float height, float r, float g, float b, float alpha) {
        batch.setColor(r, g, b, alpha);
        batch.draw(texture, x, y, width, height);
    }

    //Draws an unfilled rectangle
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

    //Draws a level object
    public void drawObject(LevelObject asset) {
        //Obtain appropriate sprite for asset type
        String image = switch (asset.type.label) {
            case "Player" -> "Player";
            case "Obstacle" -> "Brick";
            case "Hazard" -> "Hazard";
            case "Goal" -> "Goal";
            default -> "Missing"; //Will cause to use MISSING_SPRITE when drawing
        };

        //Draw rectangle of repeated sprites for object's dimensions
        for (int row = 0; row < asset.gridW; row++){
            for (int col = 0; col < asset.gridH; col++){
                sprite(toPosX(asset.gridX)+(row*cellSize)+1, toPosY(asset.gridY)+(col*cellSize)+1, (float) cellSize / 24, image); //FIXME replace 24 with an appropriate constant for the sprite size
            }
        }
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

    public void text(String text, float x, float y, float height) {
        layout.setText(font, text);
        font.draw(batch, layout, x+(height-layout.height)/2, y+(height+layout.height)/2);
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
