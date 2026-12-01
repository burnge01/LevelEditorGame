package leveleditor;

import com.badlogic.gdx.Game;

public class LevelEditorGame extends Game {
    private Renderer renderer;

    @Override
    public void create() {
        renderer = new Renderer();
        showMainMenu();
    }

    public void showMainMenu() {
        setScreen(new MainMenuScreen(this, renderer));
    }

    public void showEditor(Scene scene) {
        setScreen(new EditorScreen(this, renderer, scene));
    }

    public void showPlay(Scene scene) {
        setScreen(new PlayScreen(this, renderer, scene));
    }

    @Override
    public void dispose() {
        super.dispose();
        renderer.dispose();
    }
}
