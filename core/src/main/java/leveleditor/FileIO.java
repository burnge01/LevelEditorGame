package leveleditor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

public class FileIO {
    private static final String folder = "assets/Levels/"; //Predetermined level folder

    public static Array<String> list() {
        Array<String> names = new Array<>();
        for (FileHandle file : Gdx.files.local(folder).list(".json")) {
            names.add(file.nameWithoutExtension());
            //Adds all levels in the level folder
        }
        names.sort(); //Sort alphabetically
        return names;
    }

    public static void save(Scene scene) {
        if (scene.levelName.isEmpty()) {
            return;
            //Otherwise it will just make '.json' as a file.
        }
        Json json = new Json();
        json.setUsePrototypes(false);
        json.setOutputType(JsonWriter.OutputType.json);
        Gdx.files.local(folder+scene.levelName+".json").writeString(json.toJson(scene), false);
        //Saves level in level folder, overwrites if same-name level exists
    }

    public static Scene load(String name) {
        Scene scene = new Json().fromJson(Scene.class, Gdx.files.local(folder+name+".json"));
        //Loads the JSON from the level selected.

        if (scene.gridW != Renderer.levelW || scene.gridH != Renderer.levelH) {
            return null;
            //Incorrect level size
        }
        for (LevelObject o : scene.getObjects()) {
            if (o.gridX < 0 || o.gridY < 0 || o.gridW < 1 || o.gridH < 1 || o.gridX > Renderer.levelW - o.gridW || o.gridY > Renderer.levelH - o.gridH) {
                return null;
                //Invalid object
            }
        }
        //Validates the loaded level

        return scene;
    }
}
