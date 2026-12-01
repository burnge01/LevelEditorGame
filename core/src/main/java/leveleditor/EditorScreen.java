package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

public class EditorScreen extends ScreenAdapter {
    private static final float buttonX = 1000, buttonW = 250, buttonH = 50, buttonGap = 10, buttonTop = 700;
    private static final String[] barLabels = {"Play", "Save / Load"};
    private static final int cellSize = Renderer.cellSize;
    private final LevelEditorGame game;
    private final Renderer renderer;
    private final Scene scene;
    private AssetType active = AssetType.OBSTACLE;
    private boolean placingAsset;
    private int startX, startY, currentX, currentY;
    private LevelObject moving;
    private int grabX, grabY;
    private boolean middle;
    private float lastPosX, lastPosY;
    private Popup popup;

    public EditorScreen(LevelEditorGame game, Renderer renderer, Scene scene) {
        this.game = game;
        this.renderer = renderer;
        this.scene = scene;
    }

    @Override
    public void show() {
        renderer.setPlayPane(false);
        renderer.cameraX = renderer.cameraY = 0;

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (popup != null) {
                    if (keycode == Keys.ESCAPE) {
                        popup = null;
                    }
                } else if (keycode == Keys.ESCAPE || keycode == Keys.P) {
                    popup = new PopupMenu(null, new String[]{"Resume", "Switch Mode", "Return to Menu"}, new Runnable[]{() -> popup = null, () -> startPlay(), game::showMainMenu});
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (button == Buttons.LEFT) { //left mouse
                    if (placingAsset) {
                        int left = Math.min(startX, currentX);
                        int bottom = Math.min(startY, currentY);
                        int width = Math.abs(currentX-startX)+1;
                        int height = Math.abs(currentY-startY)+1;
                        //start point and scale
                        scene.add(new LevelObject(active, left, bottom, width, height));
                        placingAsset = false;
                    }
                    moving = null; //stops picking a new asset type from causing the most recently placed asset to move
                } else if (button == Buttons.MIDDLE) { //middle mouse
                    middle = false;
                }
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector2 mouse = renderer.window(screenX, screenY);
                if (popup != null) {
                    if (button == Buttons.LEFT) {
                        popup.click(mouse);
                    }
                    return true;
                }
                if (button == Buttons.MIDDLE) { //middle mouse
                    if (renderer.grid.contains(mouse)) {
                        middle = true;
                        lastPosX = mouse.x;
                        lastPosY = mouse.y;
                    }
                } else if (button == Buttons.LEFT) { //left mouse
                    int bar = barAt(mouse);
                    if (bar == 0) {
                        startPlay();
                        return true;
                    }
                    AssetType clicked = buttonAt(mouse);
                    if (clicked != null) {
                        active = clicked; //select asset type
                    } else if (renderer.grid.contains(mouse)) {
                        int clickedX = getCellX(mouse.x), clickedY = getCellY(mouse.y);
                        LevelObject selected = scene.getObjectAt(clickedX, clickedY);
                        if (selected != null) {
                            moving = selected;
                            grabX = clickedX-selected.gridX;
                            grabY = clickedY-selected.gridY;
                            //tracks which cell on an object is being targeted
                        } else if (scene.inBounds(clickedX, clickedY)) {
                            placingAsset = true;
                            startX = currentX = clickedX;
                            startY = currentY = clickedY;
                        }
                    }
                } else if (button == Buttons.RIGHT && renderer.grid.contains(mouse)) {
                    LevelObject selected = scene.getObjectAt(getCellX(mouse.x), getCellY(mouse.y));
                    scene.getObjects().remove(selected);
                }
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) { //mouseclick drag
                Vector2 mouse = renderer.window(screenX, screenY);
                if (middle) {
                    renderer.cameraX -= mouse.x-lastPosX;
                    renderer.cameraY -= mouse.y-lastPosY; //-= because dragging should move the opposite direction
                    lastPosX = mouse.x;
                    lastPosY = mouse.y;
                } else if (placingAsset) {
                    currentX = MathUtils.clamp(getCellX(mouse.x), 0, scene.gridW-1);
                    currentY = MathUtils.clamp(getCellY(mouse.y), 0, scene.gridH-1);
                    //drag to increase asset size during placement, clamp keeps it in the grid
                } else if (moving != null) {
                    moving.gridX = MathUtils.clamp(getCellX(mouse.x)-grabX, 0, scene.gridW-moving.gridW);
                    moving.gridY = MathUtils.clamp(getCellY(mouse.y)-grabY, 0, scene.gridH-moving.gridH);
                    //clamp keeps moved objects in the level grid
                }
                return true;
            }
        });
    }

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

    @Override
    public void render(float delta) {
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.beginPane();
        renderer.drawGrid(scene);
        for (LevelObject asset : scene.getObjects()) {
            renderer.drawObject(asset);
        }

        if (placingAsset) {
            int left = Math.min(startX, currentX);
            int bottom = Math.min(startY, currentY);
            int width = Math.abs(currentX-startX)+1;
            int height = Math.abs(currentY-startY)+1;
            renderer.rectangle(renderer.toPosX(left), renderer.toPosY(bottom), width*cellSize, height*cellSize, 0.5f, 0.5f, 0.5f, 0.5f);
        }
        renderer.endPane();

        AssetType[] types = AssetType.values();
        float y = buttonTop-buttonH;
        for (AssetType type : types) {
            if (type == active) {
                renderer.outline(buttonX, y, buttonW, buttonH, 1, 0, 0, 0, 1);
            }
            renderer.rectangle(buttonX, y, buttonW, buttonH, type.color.r, type.color.g, type.color.b, 1);
            renderer.label(type.label, buttonX, y, buttonW, buttonH);
            y -= buttonH+buttonGap;
        }

        for (int i = 0; i < barLabels.length; i++) {
            renderer.button(barLabels[i], buttonX, Renderer.gridY+i*(buttonH+buttonGap), buttonW, buttonH);
        }
        if (popup != null) {
            popup.draw(renderer);
        }

        renderer.end();
    }

    private int barAt(Vector2 point) {
        for (int i = 0; i < barLabels.length; i++) {
            if (Renderer.inside(point, buttonX, Renderer.gridY+i*(buttonH+buttonGap), buttonW, buttonH)) {
                return i;
            }
        }
        return -1;
    }

    private void startPlay() {
        if (scene.getPlayer() != null) {
            game.showPlay(scene);
        } else {
            popup = new PopupMenu("No available Starting Areas on this level", new String[] {"Ok"}, new Runnable[] {() -> popup = null});
        }
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }

    private int getCellX(float x) {
        return (int) Math.floor((x-Renderer.gridX+renderer.cameraX)/cellSize);
        //find grid of coordinate x
    }

    private int getCellY(float y) {
        return (int) Math.floor((y-Renderer.gridY+renderer.cameraY)/cellSize);
        //find grid of coordinate y
    }
}
