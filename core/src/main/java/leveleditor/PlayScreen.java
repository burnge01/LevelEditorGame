package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

public class PlayScreen extends ScreenAdapter {
    private final LevelEditorGame game;
    private final Renderer renderer;
    private final Scene scene;
    private Popup popup;

    public PlayScreen(LevelEditorGame game, Renderer renderer, Scene scene) {
        this.game = game;
        this.renderer = renderer;
        this.scene = scene;
    }

    @Override
    public void show() {
        renderer.setPlayPane(true);
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button == Buttons.LEFT && popup != null) {
                    popup.click(renderer.window(screenX, screenY));
                }
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (popup != null) {
                    if (keycode == Keys.ESCAPE) {
                        popup = null;
                    }
                } else if (keycode == Keys.ESCAPE || keycode == Keys.P) {
                    popup = new PopupMenu(null, new String[] {"Resume", "Switch Mode", "Return to Menu"}, new Runnable[] {() -> popup = null, () -> game.showEditor(scene), game::showMainMenu});
                }
                return true;
            }
        });
    }

    private void followPlayer() {
        LevelObject player = scene.getPlayer();
        if (player != null) {
            renderer.cameraX = (player.gridX+player.gridW/2f) * Renderer.cellSize-renderer.grid.width/2;
            renderer.cameraY = (player.gridY+player.gridH/2f) * Renderer.cellSize-renderer.grid.height/2;
            renderer.cameraX = MathUtils.clamp(renderer.cameraX, 0, Math.max(0, scene.gridW * Renderer.cellSize-renderer.grid.width));
            renderer.cameraY = MathUtils.clamp(renderer.cameraY, 0, Math.max(0, scene.gridH * Renderer.cellSize-renderer.grid.height));
        }
    }

    @Override
    public void render(float delta) {
        followPlayer();
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.beginPane();
        for (LevelObject asset : scene.getObjects()) {
            renderer.drawObject(asset);
        }
        renderer.endPane();

        if (popup != null) {
            popup.draw(renderer);
        }

        renderer.end();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }
}
