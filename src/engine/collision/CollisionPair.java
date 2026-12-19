package engine.collision;

import engine.core.GameObject;

public final class CollisionPair {
    private final GameObject a;
    private final GameObject b;

    public CollisionPair(GameObject a, GameObject b){
        if(a==b || a==null || b == null) throw new IllegalArgumentException("Invalid objects");
        this.a = a;
        this.b = b;
    }
    @Override
    public boolean equals(Object obj){
        if(this == obj) return true;
        if(obj instanceof CollisionPair){
            CollisionPair cP = (CollisionPair)obj;
            return (a == cP.a && b == cP.b) || (a == cP.b && b == cP.a);
        };
        return false;
    }

    @Override
    public int hashCode(){
        return System.identityHashCode(a) ^ System.identityHashCode(b);
    }

    public GameObject getA(){return a;}
    public GameObject getB(){return b;}

    @Override
    public String toString(){
        return "Collision Pair: (" + a.getClass().getSimpleName() + ", " + b.getClass().getSimpleName() + ")";
    }
}