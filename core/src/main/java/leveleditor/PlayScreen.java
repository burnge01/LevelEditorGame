package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.FPSLogger;

public class PlayScreen extends ScreenAdapter {
    private final LevelEditorGame game;
    private final Renderer renderer;
    private final Scene scene;
    private Popup popup;
    private final Physics physics;
    private float time;
    private final FPSLogger fps = new FPSLogger();

    private String currentPlayerAnimation = "RUNNING"; //Should be set to either "IDLE", "RUNNING", or "JUMPING" whenever the player's animation changes

    public PlayScreen(LevelEditorGame game, Renderer renderer, Scene scene) {
        this.game = game;
        this.renderer = renderer;
        this.scene = scene;
        physics = new Physics(scene);
    }

    //Runs when the screen becomes active
    @Override
    public void show() {
        renderer.setPlayPane(true);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) { //Input listener for clicks
                if (button == Buttons.LEFT && popup != null) {
                    popup.click(renderer.window(screenX, screenY));
                }
                return true;
            }

            @Override
            public boolean keyDown(int keycode) { //Input listener for keyboard
                if (popup != null) {
                    if (keycode == Keys.ESCAPE) { //If a pause popup is open and the key was ESC, close the popup
                        popup = null;
                    }
                } else if (keycode == Keys.ESCAPE || keycode == Keys.P) { //If the key was ESC or P, open the pause menu
                    popup = new PopupMenu(null, new String[] {"Resume", "Switch Mode", "Return to Menu"}, new Runnable[] {() -> popup = null, () -> game.showEditor(scene), game::showMainMenu});
                }
                return true;
            }
        });
    }

    //Move the camera to follow the player character (if one is present in the level)
    private void followPlayer() {
        LevelObject player = scene.getPlayer();
        if (player != null) {
            renderer.cameraX = (player.posX+player.gridW/2f) * Renderer.cellSize-renderer.grid.width/2;
            renderer.cameraY = (player.posY+player.gridH/2f) * Renderer.cellSize-renderer.grid.height/2;
            renderer.cameraX = MathUtils.clamp(renderer.cameraX, 0, Math.max(0, scene.gridW * Renderer.cellSize-renderer.grid.width));
            renderer.cameraY = MathUtils.clamp(renderer.cameraY, 0, Math.max(0, scene.gridH * Renderer.cellSize-renderer.grid.height));
        }
    }

    //Draw the screen each relevant frame
    @Override
    public void render(float delta) {
        fps.log(); //NFR-01
        if (popup == null && !physics.complete) {
            time += delta;
            physics.moveFrame(delta); //Sends time since last frame
        }
        LevelObject player = scene.getPlayer();
        if (player != null) {
            if (!player.onGround) {
                currentPlayerAnimation = "JUMP";
            } else if (player.velX != 0) {
                currentPlayerAnimation = "RUNNING";
            } else {
                currentPlayerAnimation = "IDLE";
            }
        }
        if (physics.complete && popup == null) {
            popup = new PopupMenu(String.format("Level Complete! Time: %.2fs", time), new String[] {"Switch Mode", "Return to Menu"}, new Runnable[] {() -> game.showEditor(scene), game::showMainMenu});
            //Player reaches the goal, level complete
        }
        followPlayer(); //Move the camera to the player character
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.beginPane();
        for (LevelObject asset : scene.getObjects()) { //Draw each object into the scene
            if (asset.type != AssetType.PLAYER) {
                renderer.drawObject(asset);
            } else {
                renderer.drawPlayer(asset, currentPlayerAnimation);
            }
        }
        renderer.endPane();

        if (popup != null) { //Draw any present popup
            popup.draw(renderer);
        }

        renderer.end();
    }

    //Resize the window when user attempts to
    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }
}
