package demo;
import java.awt.Color;
import java.awt.Graphics;

import engine.collision.CircleCollider;
import engine.core.GameObject;
import engine.math.Vector2;

public class PhysicsBall extends GameObject{
    public PhysicsBall(double x, double y, double radius){
        super(x,y,radius*2,radius*2);
        CircleCollider collider = new CircleCollider(this, radius);
        collider.setOffset(new Vector2(radius,radius));
        setCollider(collider);
        setColor(Color.ORANGE);
        setRestitution(0.8);
        setFriction(1.0);
        setMaxSpeed(600);
        setStatic(false);
        setIsTrigger(false);
        setCollisionEnabled(true);
    }

    @Override
    public void render(Graphics g){
        g.setColor(getColor());
        g.fillOval((int)getX(),(int)getY(),(int)getWidth(),(int)getHeight());
    }

    @Override
    public void update(){}
}
