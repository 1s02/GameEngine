package engine.collision;
import engine.core.GameObject;
import engine.math.Vector2;

public abstract class Collider {
    protected GameObject owner;
    protected Vector2 offset = new Vector2(0,0);
    
    public Collider(GameObject owner){
        this.owner = owner;
    }

    public GameObject getOwner() {return owner;}

    public Vector2 getOffset() {return offset;}
    public void setOffset(Vector2 offset) {this.offset = offset;}
    
    public Vector2 getWorldPosition(){
        return owner.getPosition().add(offset);
    }
    
    public abstract AABB getAABB();
}
