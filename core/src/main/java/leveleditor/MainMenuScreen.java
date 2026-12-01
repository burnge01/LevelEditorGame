package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

public class MainMenuScreen extends ScreenAdapter {
    private static final String[] labels = {"Level Editor", "Play", "Exit"};
    private static final float buttonW = 400, buttonH = 60, buttonGap = 20, buttonTop = 360;
    private static final float titleW = 500, titleH = 120, titleY = 480;
    private final LevelEditorGame game;
    private final Renderer renderer;

    public MainMenuScreen(LevelEditorGame game, Renderer renderer) {
        this.game = game;
        this.renderer = renderer;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector2 mouse = renderer.window(screenX, screenY);
                if (button != Buttons.LEFT) {
                    return true;
                }
                int clicked = buttonAt(mouse);
                if (clicked == 0) {
                    game.showEditor(new Scene(Renderer.levelW, Renderer.levelH));
                } else if (clicked == 1) {
                    game.showPlay(new Scene(Renderer.levelW, Renderer.levelH));
                } else if (clicked == 2) {
                    Gdx.app.exit();
                }
                return true;
            }
        });
    }

    private int buttonAt(Vector2 point) {
        for (int i = 0; i < labels.length; i++) {
            if (Renderer.inside(point, (Renderer.viewportW-buttonW)/2, buttonTop-i*(buttonH+buttonGap), buttonW, buttonH)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.outline((Renderer.viewportW-titleW)/2, titleY, titleW, titleH, 1, 0, 0, 0, 1);
        renderer.label("Level Editor Game", (Renderer.viewportW-titleW)/2, titleY, titleW, titleH, 2);
        for (int i = 0; i < labels.length; i++) {
            renderer.button(labels[i], (Renderer.viewportW-buttonW)/2, buttonTop-i*(buttonH+buttonGap), buttonW, buttonH);
        }

        renderer.end();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }
}
