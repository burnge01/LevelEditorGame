package leveleditor;

import com.badlogic.gdx.Game;

public class LevelEditorGame extends Game {
    private Renderer renderer;

    @Override
    public void create() {
        renderer = new Renderer();
        setScreen(new EditorScreen(renderer, new Scene(Renderer.levelW, Renderer.levelH)));
    }

    @Override
    public void dispose() {
        super.dispose();
        renderer.dispose();
    }
}
