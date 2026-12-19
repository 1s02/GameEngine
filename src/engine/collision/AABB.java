package engine.collision;
import engine.math.Vector2;

public final class AABB {
    private final double minX;
    private final double minY;
    private final double maxX;
    private final double maxY;

    public AABB(double minX, double minY,double maxX, double maxY){
        if(minX > maxX || minY > maxY || !Double.isFinite(minX) || !Double.isFinite(minY) || !Double.isFinite(maxX) || !Double.isFinite(maxY)) throw new IllegalArgumentException("invalid dimensions");
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
    }

    public boolean overlaps(AABB other){
        return maxX >= other.minX && minX <= other.maxX && maxY >= other.minY && minY <= other.maxY;
    }

    public boolean contains(Vector2 point){
        double x = point.getX();
        double y = point.getY();
        return x >= minX && x<= maxX && y >= minY && y <=maxY;
    }

    public boolean contains(AABB other){
        return minX <= other.minX && maxX >= other.maxX && minY <= other.minY && maxY >= other.maxY; 
    }

    public AABB union(AABB other){
        return new AABB(Math.min(minX,other.minX),Math.min(minY,other.minY),Math.max(maxX,other.maxX),Math.max(maxY,other.maxY));
    }

    public AABB expand(double amount){
        if(amount < 0 || !Double.isFinite(amount)) throw new IllegalArgumentException("Invalid expansion amount");
        return new AABB(minX - amount,minY - amount, maxX + amount, maxY + amount);
    }

    public AABB translate(Vector2 displacement){
        if(displacement == null || !displacement.isFinite()) throw new IllegalArgumentException("Invalid expansion amount");
        return new AABB(minX + displacement.getX(), minY + displacement.getY(), maxX + displacement.getX(), maxY + displacement.getY());
    }

    public Vector2 getCenter(){
        return new Vector2(minX + getWidth()/2.0,minY + getHeight()/2.0);
    }


    public double getWidth(){return maxX-minX;}
    public double getHeight(){return maxY-minY;}
    public double getArea(){return getWidth() * getHeight();}
    public double getPerimeter(){return 2*(getWidth() + getHeight());}
    public boolean isFinite(){return Double.isFinite(minX) && Double.isFinite(minY) && Double.isFinite(maxX) && Double.isFinite(maxY);}
    public double getMinX() {return minX;}
    public double getMinY() {return minY;}
    public double getMaxX() {return maxX;}
    public double getMaxY() {return maxY;}
    @Override
    public String toString(){
        return "AABB(minX: " + minX + ", minY: " + minY + ", maxX: " +  maxX + ", maxY: " + maxY + ")";
    }

}