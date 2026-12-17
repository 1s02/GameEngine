package engine.scene;
import java.util.HashMap;

import engine.core.Engine;

public class SceneManager {
    private Engine engine;
    private HashMap<String, Scene> scenes = new HashMap<>();
    private Scene currentScene;
    private Scene pendingScene;
    
    public SceneManager(Engine engine){
        this.engine = engine;
    }

    public void addScene(Scene scene){
        if(scene == null || scene.getEngine() != engine || hasScene(scene.getName()))return;
        scenes.put(scene.getName(), scene);
    }

    public Scene getScene(String name){return scenes.get(name);}

    public boolean hasScene(String name){return scenes.containsKey(name);}
    
    public Scene getCurrentScene(){return currentScene;}

    public void switchScene(String name){
        if(currentScene == scenes.get(name))return;
        if(hasScene(name)){
            if(getCurrentScene() != null)getCurrentScene().onExit();
            pendingScene = scenes.get(name);
        }
    }

    public void update(){
        if(currentScene != null){currentScene.update();}
    }

    public void processSceneTransition(){
        if(pendingScene == null) return;
        Scene tempScene = pendingScene;
        pendingScene = null;
        if(currentScene != null) currentScene.onExit(); 
        engine.getCamera().setTarget(null);
        engine.clearObjectsImmediately();
        currentScene = tempScene;
        currentScene.onEnter();
    }
}
