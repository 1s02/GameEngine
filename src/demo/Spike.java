package demo;
import java.awt.Color;

import engine.core.GameObject;

public class Spike extends GameObject{
    public Spike(double x, double y, double width, double height){
        super(x,y,width,height);
        setStatic(true);
        setIsTrigger(true);
        setColor(Color.RED);
    }

    @Override 
    public void onCollision(GameObject object){
        if(object instanceof TestObject){
            ((TestObject)object).takeDamage(10);
        }
    }

    @Override
    public void update() {
    }
    
}
