package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.ScreenUtils;

import com.badlogic.gdx.utils.Json;

import java.io.*;
import java.util.Scanner;

public class EditorScreen extends ScreenAdapter {
    private static final float buttonX = 1000, buttonW = 250, buttonH = 50, buttonGap = 10, buttonTop = 700;
    private static final String[] barLabels = {"Play", "Save", "Load"}; //Strings for button labels; contents of this array determine which and how many buttons are present
    private static final int cellSize = Renderer.cellSize;
    private final LevelEditorGame game;
    private final Renderer renderer;
    private Scene scene;
    private AssetType active = AssetType.OBSTACLE; //Tracks what kind of level object is "equipped" on the mouse/paintbrush; defaults to collision/wall when the editor first opens
    private boolean placingAsset; //Tracks whether the user is currently click-dragging to place an object in the level
    private int startX, startY, currentX, currentY; //Tracks the rectangle-coordinates for click-dragging to place objects
    private LevelObject moving; //Tracks the object that is being drag-relocated by the user, if any
    private int grabX, grabY; //Used for moving a drag-relocated object
    private boolean middle; //Tracks whether the middle mouse button is being held
    private float lastPosX, lastPosY; //Tracks the coordinates of the mouse on the last frame (for the purposes of tracking click-drag inputs)
    private Popup popup;

    public EditorScreen(LevelEditorGame game, Renderer renderer, Scene scene) {
        this.game = game;
        this.renderer = renderer;
        this.scene = scene;
    }

    //Runs when the screen becomes active
    @Override
    public void show() {
        renderer.setPlayPane(false);
        renderer.cameraX = renderer.cameraY = 0; //Recenter the camera

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) { //Input listener for keyboard
                if (popup != null) {
                    if (keycode == Keys.ESCAPE) { //If a pause popup is open and the key was ESC, close the popup
                        popup = null;
                    }
                } else if (keycode == Keys.ESCAPE || keycode == Keys.P) { //If the key was ESC or P, open the pause menu
                    popup = new PopupMenu(null, new String[]{"Resume", "Switch Mode", "Return to Menu"}, new Runnable[]{() -> popup = null, () -> startPlay(), game::showMainMenu});
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) { //Input listener for releasing clicks
                if (button == Buttons.LEFT) {
                    if (placingAsset) { //If action was releasing left mouse as part of a drag-and-place, add the relevant object to the level
                        //Obtain scaling of new object
                        int left = Math.min(startX, currentX);
                        int bottom = Math.min(startY, currentY);
                        int width = Math.abs(currentX-startX)+1;
                        int height = Math.abs(currentY-startY)+1;
                        //Add object to scene
                        scene.add(new LevelObject(active, left, bottom, width, height));
                        placingAsset = false;
                    }
                    moving = null; //Stops bug where picking a new asset type causes the most recently placed asset to move
                } else if (button == Buttons.MIDDLE) { //Mark that the middle mouse button was released if it was
                    middle = false;
                }
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) { //Input listener for clicks
                Vector2 mouse = renderer.window(screenX, screenY);
                if (popup != null) {
                    if (button == Buttons.LEFT) { //If a popup is open and the input was a left click, inform the popup that it was clicked
                        popup.click(mouse);
                    }
                    return true;
                }
                if (button == Buttons.MIDDLE) { //If input was mouse middle, start drag-panning
                    if (renderer.grid.contains(mouse)) {
                        middle = true;
                        lastPosX = mouse.x;
                        lastPosY = mouse.y;
                    }
                } else if (button == Buttons.LEFT) { //Left mouse click
                    int bar = barAt(mouse);
                    if (bar == 0) { //Start the game if the play button was clicked
                        startPlay();
                        return true;
                    } else if (bar == 1) { //Save button
                        saveLevel();
                        return true;
                    } else if (bar == 2) { //Load button
                        loadLevel();
                        return true;
                    }
                    AssetType clicked = buttonAt(mouse);
                    if (clicked != null) { //"Equip" object on the mouse if one was just selected from the object palette
                        active = clicked;
                    } else if (renderer.grid.contains(mouse)) {
                        int clickedX = getCellX(mouse.x), clickedY = getCellY(mouse.y);
                        LevelObject selected = scene.getObjectAt(clickedX, clickedY);
                        if (selected != null) { //Grab and start dragging an object in the level if one was just clicked
                            moving = selected;
                            grabX = clickedX-selected.gridX;
                            grabY = clickedY-selected.gridY;
                            //tracks which cell on an object is being targeted
                        } else if (scene.inBounds(clickedX, clickedY)) { //Start drawing a rectangle of objects if an empty space was clicked
                            placingAsset = true;
                            startX = currentX = clickedX;
                            startY = currentY = clickedY;
                        }
                    }
                } else if (button == Buttons.RIGHT && renderer.grid.contains(mouse)) { //Delete an object from the level if it was right-clicked
                    LevelObject selected = scene.getObjectAt(getCellX(mouse.x), getCellY(mouse.y));
                    scene.getObjects().remove(selected);
                }
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) { //Input listener for mouse click-drag
                Vector2 mouse = renderer.window(screenX, screenY);
                if (middle) { //If the input key is the middle mouse, drag-pan the screen based on the distance moves
                    renderer.cameraX -= mouse.x-lastPosX;
                    renderer.cameraY -= mouse.y-lastPosY; //-= because dragging should move the opposite direction
                    lastPosX = mouse.x;
                    lastPosY = mouse.y;
                } else if (placingAsset) { //If placing an asset, resize it based on mouse position
                    currentX = MathUtils.clamp(getCellX(mouse.x), 0, scene.gridW-1); //Clamp keeps it in the grid
                    currentY = MathUtils.clamp(getCellY(mouse.y), 0, scene.gridH-1);
                } else if (moving != null) { //If dragging an asset, move it
                    moving.gridX = MathUtils.clamp(getCellX(mouse.x)-grabX, 0, scene.gridW-moving.gridW); //clamp keeps moved objects on the level grid
                    moving.gridY = MathUtils.clamp(getCellY(mouse.y)-grabY, 0, scene.gridH-moving.gridH);
                }
                return true;
            }
        });
    }

    //Check to see which button from the object palette is hovered (if any)
    //Return an enum constant for the appropriate object type or null if none of them
    private AssetType buttonAt(Vector2 point) {
        AssetType[] types = AssetType.values();
        float y = buttonTop-buttonH;
        for (AssetType type : types) {
            if (point.x >= buttonX && point.x <= buttonX+buttonW && point.y >= y && point.y <= y+buttonH) {
                return type;
            }
            y -= buttonH+buttonGap;
        }
        return null;
    }

    //Draw the screen each relevant frame
    @Override
    public void render(float delta) {
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.beginPane();
        renderer.drawGrid(scene);
        for (LevelObject asset : scene.getObjects()) { //Draw each object into the scene
            renderer.drawObject(asset);
        }

        if (placingAsset) { //While click-dragging to place objects, draw object location/size preview
            int left = Math.min(startX, currentX);
            int bottom = Math.min(startY, currentY);
            int width = Math.abs(currentX-startX)+1;
            int height = Math.abs(currentY-startY)+1;
            renderer.rectangle(renderer.toPosX(left), renderer.toPosY(bottom), width*cellSize, height*cellSize, 0.5f, 0.5f, 0.5f, 0.5f);
        }
        renderer.endPane();

        AssetType[] types = AssetType.values();
        float y = buttonTop-buttonH;
        for (AssetType type : types) { //Draw selection-outline on selected button from object palette
            if (type == active) {
                renderer.outline(buttonX, y, buttonW, buttonH, 1, 0, 0, 0, 1);
            }
            renderer.rectangle(buttonX, y, buttonW, buttonH, type.color.r, type.color.g, type.color.b, 1);
            renderer.label(type.label, buttonX, y, buttonW, buttonH);
            y -= buttonH+buttonGap;
        }

        for (int i = 0; i < barLabels.length; i++) { //Draw sidebar buttons
            renderer.button(barLabels[i], buttonX, Renderer.gridY+i*(buttonH+buttonGap), buttonW, buttonH);
        }

        if (popup != null) { //Draw popup, if any
            popup.draw(renderer);
        }

        renderer.end();
    }

    //Check to see which sidebar button the mouse is hovering (if any)
    //Return an index number for the hovered button or -1 if none of them
    private int barAt(Vector2 point) {
        for (int i = 0; i < barLabels.length; i++) {
            if (Renderer.inside(point, buttonX, Renderer.gridY+i*(buttonH+buttonGap), buttonW, buttonH)) {
                return i;
            }
        }
        return -1;
    }

    //Transition to play move
    //Display an error popup if no player character is present in the level
    private void startPlay() {
        if (scene.getPlayer() != null) {
            game.showPlay(scene);
        } else {
            popup = new PopupMenu("No available Starting Areas on this level", new String[] {"Ok"}, new Runnable[] {() -> popup = null});
        }
    }

    //Stores scene data in JSON file
    private void saveLevel() {
        //FIXME add I/O feedback to user
        Json json = new Json();
        json.setUsePrototypes(false);
        PrintWriter outputWriter;
        try {
            outputWriter = new PrintWriter("testSave.json");
        } catch (Exception e) {

            System.out.println("Error" + e);
            return;
        }

        json.setOutputType(JsonWriter.OutputType.json);
        outputWriter.print(json.toJson(scene));
        outputWriter.close();
    }

    //Replaces active scene with data in JSON file
    private void loadLevel() {
        //FIXME add I/O feedback to user
        Scanner inputReader;
        try {
            inputReader = new Scanner(new File("testSave.json"));
        } catch (Exception e){
            System.out.println("Error" + e);
            return;
        }

        //JsonReader inReader = new JsonReader();
        Json json = new Json();

        //Read json text
        String jsonText = inputReader.nextLine();
        Scene loadedScene;
        try {
            loadedScene = json.fromJson(Scene.class, jsonText);
            scene = loadedScene;
        } catch (Exception e) {
            System.out.println("Error" + e);
        }
        inputReader.close();
    }

    //Resize the window when user attempts to
    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }

    //Get grid cell x coordinate of a pixel coordinate x
    private int getCellX(float x) {
        return (int) Math.floor((x-Renderer.gridX+renderer.cameraX)/cellSize);
    }

    //Get grid cell y coordinate of a pixel coordinate y
    private int getCellY(float y) {
        return (int) Math.floor((y-Renderer.gridY+renderer.cameraY)/cellSize);
    }
}
