package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

public class MainMenuScreen extends ScreenAdapter {
    private static final String[] labels = {"Level Editor", "Play", "Exit"}; //Strings for button labels; contents of this array help determine which and how many buttons are present
    private static final String[] icons = {"EditIcon", "PlayIcon", "ExitIcon"}; //Strings for names of button icons;
    private static final float buttonW = 400, buttonH = 60, buttonGap = 20, buttonTop = 360; //Button size configurations
    private static final float titleW = 170, titleY = 480; //Title size configuration
    private final LevelEditorGame game;
    private final Renderer renderer;
    private Popup popup;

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
                if (popup != null) {
                    popup.click(mouse);
                    return true;
                }
                int clicked = buttonAt(mouse); //Determine which menu button was pressed (if any)
                if (clicked == 0) { //Process button click as applicable
                    game.showEditor(new Scene(Renderer.levelW, Renderer.levelH));
                } else if (clicked == 1) {
                    popup = new PopupIO(null, game::showPlay, () -> popup = null); //Open level loading menu
                } else if (clicked == 2) {
                    Gdx.app.exit();
                }
                return true;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) { //Input listener for the mouse wheel, used to scroll the level list
                if (popup != null) {
                    popup.scroll((int) amountY);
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

        //Draw title
        renderer.sprite((Renderer.viewportW - titleW) /2, titleY, 2, "Title");

        //Draw a button for each string in the labels array
        for (int i = 0; i < labels.length; i++) {
            renderer.button(labels[i], (Renderer.viewportW-buttonW)/2, buttonTop-i*(buttonH+buttonGap), buttonW, buttonH); //Draw button
            renderer.sprite((-48 + (Renderer.viewportW - buttonW) / 2), (float) (buttonTop-i*(buttonH + buttonGap)+(0.5*buttonH)-12), 2, icons[i]); //Draw icon //FIXME replace 48 and 12 with an appropriate global for icon width
        }

        if (popup != null) {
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
