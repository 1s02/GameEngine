package demo;
import java.awt.Color;

import engine.core.Engine;
import engine.core.GameObject;

public class HealthPotion extends GameObject{
    private Engine engine;
    public HealthPotion(double x, double y, double width, double height, Engine engine){
        super(x,y,width,height);
        this.engine = engine;
        setStatic(true);
        setIsTrigger(true);
        setColor(Color.GREEN);
    }

    @Override 
    public void onCollision(GameObject object){
        if(object instanceof TestObject){
            ((TestObject)object).heal(25);
            engine.removeObject(this);
        }
    }

    @Override
    public void update() {
    }

}
