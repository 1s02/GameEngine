package demo;
import java.awt.Color;

import engine.core.GameObject;
public class PhysicsBox extends GameObject{

    public PhysicsBox(double x, double y, double width, double height){
        super(x,y,width,height);
        setColor(Color.ORANGE);
        setGravityEnabled(false);
        setFriction(1.0);
        setMaxSpeed(600);
        setStatic(false);
        setIsTrigger(false);
        setCollisionEnabled(true);
    }

    @Override
    public void update(){}

}