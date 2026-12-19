package engine.collision;
import engine.core.GameObject;
import engine.math.Vector2;

public class CircleCollider extends Collider {
    private double radius;
    public CircleCollider(GameObject owner, double radius){
        super(owner);
        if (!(radius > 0) || !Double.isFinite(radius))throw new IllegalArgumentException("Invalid collider radius");
        this.radius = radius;
    }

    @Override
    public AABB getAABB(){
        return new AABB(getLeft(),getTop(),getRight(),getBottom());
    }

    public double getRadius() {return radius;}
    public void setRadius(double radius) {if(radius > 0  && Double.isFinite(radius))this.radius = radius;}
    public double getLeft() {return getWorldPosition().getX() - radius;}
    public double getRight() {return getWorldPosition().getX() + radius;}
    public double getTop() {return getWorldPosition().getY() - radius;}
    public double getBottom() {return getWorldPosition().getY() + radius;}
    public Vector2 getCenter(){return getWorldPosition();}


}
