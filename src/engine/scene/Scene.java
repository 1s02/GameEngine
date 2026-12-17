package engine.scene;
import engine.core.Engine;

public abstract class Scene{
    protected Engine engine;
    protected String name;

    public Scene(Engine engine, String name){
        this.engine = engine;
        this.name = name;
    }

    public abstract void onEnter();
    public void onExit(){}
    public void update(){}

    public Engine getEngine(){return engine;}
    public String getName(){return name;}
}