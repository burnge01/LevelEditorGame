package io.github.burnge01;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class LevelEditorGame extends Game {
    @Override
    public void create() {
        setScreen(new FirstScreen());
    }
}