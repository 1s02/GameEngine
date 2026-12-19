package engine.collision;
import engine.core.GameObject;
import engine.math.Vector2;

public class BoxCollider extends Collider{
    private double width;
    private double height;

    public BoxCollider(GameObject owner, double width, double height) {
        super(owner);
        if (!(width > 0) || !(height > 0)) {
            throw new IllegalArgumentException("Invalid collider dimensions");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public AABB getAABB(){
        return new AABB(getLeft(),getTop(),getRight(),getBottom());
    }

    public double getWidth() {return width;}
    public void setWidth(double width) {if(width > 0)this.width = width;}
    public double getHeight() {return height;}
    public void setHeight(double height) {if(height > 0)this.height = height;}
    public double getLeft() {return getWorldPosition().getX();}
    public double getRight() {return getLeft() + width;}
    public double getTop() {return getWorldPosition().getY();}
    public double getBottom() {return getTop() + height;}
    public Vector2 getCenter(){return new Vector2((getLeft() + getRight())/2, (getTop() + getBottom())/2);}
    
}
