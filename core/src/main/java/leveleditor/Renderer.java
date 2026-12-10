package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Renderer {
    //Window, cell, and other basic configurations
    public static final int viewportW = 1280, viewportH = 720; //window starts at 1280x720, but can be resized by the user
    public static final int cellSize = 25; //cell size, can set up mousewheel to dynamically resize if desired
    public static final int levelW = 200, levelH = 100; //natural size of the level (maybe let user choose this?)
    public static final int gridX = 30, gridY = 30, gridW = 960, gridH = 670;
    private static final float fontScale = 1f;
    public final OrthographicCamera camera = new OrthographicCamera();
    public final Viewport viewport = new FitViewport(viewportW, viewportH, camera);
    public final SpriteBatch batch = new SpriteBatch();
    public final Texture texture; //"Blank" texture used for drawing plain shapes
    public final BitmapFont font = new BitmapFont();
    public final Rectangle grid = new Rectangle(gridX, gridY, gridW, gridH);
    public float cameraX, cameraY;

    //Sprite and image fields
    private Map<String, Sprite> GameSprites;
    private final Sprite MISSING_TEXTURE = new Sprite(new Texture("Sprites/MISSING_TEXTURE.png"));
    private static final int spriteSize = 24;
    private Animation<TextureRegion> playerWalk; //Stores images for player's animated walk cycle
    String currentPlayerAnimation = "IDLE"; //Tracks the animation the player is currently playing
    private float animationClock; //Keeps time elapsed for purposes of animating player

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
            Map<String, Sprite> unsyncedSprites = new HashMap<>(); //Temporary storage for initial gathering of files

            //Gather image files
            unsyncedSprites.put("Brick", new Sprite(new Texture("Sprites/Brick.png")));
            unsyncedSprites.put("EditIcon", new Sprite(new Texture("Sprites/EditIcon.png")));
            unsyncedSprites.put("Goal", new Sprite(new Texture("Sprites/Goal.png")));
            unsyncedSprites.put("Hazard", new Sprite(new Texture("Sprites/Hazard.png")));
            unsyncedSprites.put("Player", new Sprite(new Texture("Sprites/Player_Idle.png")));
            unsyncedSprites.put("Player_Jump", new Sprite(new Texture("Sprites/Player_Jump.png")));
            unsyncedSprites.put("ExitIcon", new Sprite(new Texture("Sprites/ExitIcon.png")));
            unsyncedSprites.put("PlayIcon", new Sprite(new Texture("Sprites/PlayIcon.png")));
            unsyncedSprites.put("Title", new Sprite(new Texture("Sprites/Title.png")));
            GameSprites = Collections.synchronizedMap(unsyncedSprites); //Makes the Hashmap thread-safe

            //Prepare animation materials for player's walk cycle
            int PLAYER_SHEET_COLS = 5;
            Texture walkSheet = new Texture("Sprites/Player_Running.png"); //NOTE: All sprites in Player's spritesheet should be on the same/only row.
            TextureRegion[][] tmp = TextureRegion.split(walkSheet,walkSheet.getWidth()/ PLAYER_SHEET_COLS, walkSheet.getHeight());
            TextureRegion[] walkFrames = new TextureRegion[PLAYER_SHEET_COLS];
            System.arraycopy(tmp[0], 0, walkFrames, 0, PLAYER_SHEET_COLS);
            playerWalk = new Animation<TextureRegion>(0.025f, walkFrames);

            animationClock = 0f;

        } catch (Exception e){
            System.out.print("ERROR LOADING SPRITES: " + e + "\n");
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

    //Creates the grid pattern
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
    }

    //Draws a static level object
    public void drawObject(LevelObject asset) {
        //Obtain appropriate sprite for asset type
        String image = switch (asset.type.label) {
            case "Player" -> "Player";
            case "Obstacle" -> "Brick";
            case "Hazard" -> "Hazard";
            case "Goal" -> "Goal";
            default -> "MISSING"; //Will cause sprite() to use MISSING_SPRITE when drawing
        };

        //Draw rectangle of repeated sprites for object's dimensions
        for (int row = 0; row < asset.gridW; row++){
            for (int col = 0; col < asset.gridH; col++){
                sprite(toPosX(asset.gridX)+(row*cellSize)+1, toPosY(asset.gridY)+(col*cellSize)+1, (float) cellSize / spriteSize, image);
            }
        }
    }

    //Draw a sprite/image
    public void sprite(float x, float y, float scale, String imageName){
        if (!imageName.equals("MISSING") && GameSprites.containsKey(imageName)) {
            Sprite image = GameSprites.get(imageName); //Obtain sprite from dictionary
            //Draw sprite
            image.setPosition(x,y);
            image.setScale(scale, scale);
            image.draw(batch);
        } else {
            //Draw missing texture placeholder if desired sprite not found or args explicitly ask for missing texture
            MISSING_TEXTURE.setPosition(x,y);
            MISSING_TEXTURE.setScale(scale, scale);
            batch.draw(MISSING_TEXTURE, x, y);
        }
    }

    //Draw animated player character (for use in play screen)
    public void drawPlayer(LevelObject player, String newAnimation){
        if (newAnimation.equals(currentPlayerAnimation)){
            animationClock += Gdx.graphics.getDeltaTime(); //Accumulate elapsed animation time
        } else {
            currentPlayerAnimation = newAnimation;
            animationClock = 0; //Play animation from first frame if changing animations
        }

        //Ready coordinates for where player should be drawn
        float x = toPosX(player.gridX)+1;
        float y = toPosY(player.gridY)+1;
        float scale = (float) cellSize / spriteSize;

        //Draw texture as appropriate for current animation or static pose
        switch (currentPlayerAnimation) {
            case "IDLE":
                sprite(x, y, scale, "Player");
                break;
            case "RUNNING":
                batch.setColor(Color.WHITE);
                batch.draw(playerWalk.getKeyFrame(animationClock, true), x, y);
                break;
            case "JUMP":
                sprite(x, y, scale, "Player_Jump");
                break;
        }
    }

    //Draw a button texture
    public void button(String text, float x, float y, float width, float height) {
        rectangle(x, y, width, height, 0.85f, 0.85f, 0.85f, 1);
        outline(x, y, width, height, 1, 0, 0, 0, 1);
        label(text, x, y, width, height);
    }

    //Draw a text label
    public void label(String text, float x, float y, float width, float height) {
        layout.setText(font, text);
        font.draw(batch, layout, x+(width-layout.width)/2, y+(height+layout.height)/2);
    }

    public void text(String text, float x, float y, float height) {
        layout.setText(font, text);
        font.draw(batch, layout, x+(height-layout.height)/2, y+(height+layout.height)/2);
    }

    //Returns whether a point lies within a given area
    public static boolean inside(Vector2 point, float x, float y, float width, float height) {
        return point.x >= x && point.x <= x+width && point.y >= y && point.y <= y+height;
    }

    //Create window
    public Vector2 window(int screenX, int screenY) {
        return viewport.unproject(mouse.set(screenX, screenY));
    }

    //Resize window
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    //Returns global x-coordinate given a grid x-coordinate
    public float toPosX(float cellX) {
        return grid.x-cameraX+cellX*cellSize;
    }

    //Returns global y-coordinate given a grid x-coordinate
    public float toPosY(float cellY) {
        return grid.y-cameraY+cellY*cellSize;
    }

    //Dispose method
    public void dispose() {
        batch.dispose();
        texture.dispose();
        font.dispose();
    }
}
