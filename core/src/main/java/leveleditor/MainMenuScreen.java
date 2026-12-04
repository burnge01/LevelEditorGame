package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

public class MainMenuScreen extends ScreenAdapter {
    private static final String[] labels = {"Level Editor", "Play", "Exit"}; //Strings for button labels; contents of this array determine which and how many buttons are present
    private static final float buttonW = 400, buttonH = 60, buttonGap = 20, buttonTop = 360; //Button size configurations
    private static final float titleW = 500, titleH = 120, titleY = 480; //Title size configuration
    private final LevelEditorGame game;
    private final Renderer renderer;

    public MainMenuScreen(LevelEditorGame game, Renderer renderer) {
        this.game = game;
        this.renderer = renderer;
    }

    //Runs when the screen becomes active
    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) { //Input listener for detecting clicks on the screen
                Vector2 mouse = renderer.window(screenX, screenY);
                if (button != Buttons.LEFT) { //Ignore this event unless it's a left-mouse click
                    return true;
                }
                int clicked = buttonAt(mouse); //Determine which menu button was pressed (if any)
                if (clicked == 0) { //Process button click as applicable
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

    //Check to see which button the mouse is hovering (if any)
    //Return an index number for the hovered button or -1 if none of them
    private int buttonAt(Vector2 point) {
        for (int i = 0; i < labels.length; i++) {
            if (Renderer.inside(point, (Renderer.viewportW-buttonW)/2, buttonTop-i*(buttonH+buttonGap), buttonW, buttonH)) {
                return i;
            }
        }
        return -1;
    }

    //Draw the screen each relevant frame
    @Override
    public void render(float delta) {
        ScreenUtils.clear(1, 1, 1, 1);
        renderer.begin();

        renderer.outline((Renderer.viewportW-titleW)/2, titleY, titleW, titleH, 1, 0, 0, 0, 1);
        renderer.label("Level Editor Game", (Renderer.viewportW-titleW)/2, titleY, titleW, titleH); //Draw title
        for (int i = 0; i < labels.length; i++) { //Draw a button for each string in the labels array
            renderer.button(labels[i], (Renderer.viewportW-buttonW)/2, buttonTop-i*(buttonH+buttonGap), buttonW, buttonH);
        }

        renderer.end();
    }

    //Resize the window when user attempts to
    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }
}
