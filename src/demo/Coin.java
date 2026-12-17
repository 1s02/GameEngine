package demo;
import java.awt.Color;
import java.awt.Graphics;

import engine.core.Engine;
import engine.core.GameObject;

public class Coin extends GameObject{
    private Engine e;
    public Coin(double x, double y, double width, double height, Engine e){
        super(x,y,width,height);
        setStatic(true);
        setIsTrigger(true);
        this.e = e;
        this.color = Color.YELLOW;
    }
    @Override
    public void update() {
    }

    @Override 
    public void onCollision(GameObject object){
        if(object instanceof TestObject){
            e.removeObject(this);
        }
    }

    @Override
    public void render(Graphics g) {
        g.setColor(color);
        g.fillOval((int)getX(),(int)getY(),(int)width,(int)height);
    }
    
}
