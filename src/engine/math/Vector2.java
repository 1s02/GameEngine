package engine.math;

public class Vector2 {
    private double x;
    private double y;
    public Vector2(double x, double y){
        this.x = x;
        this.y = y;
    }

    public Vector2 add(Vector2 other){
        return new Vector2(x + other.x, y + other.y);
    }

    public Vector2 subtract(Vector2 other){
        return new Vector2(x - other.x , y - other.y);
    }

    public Vector2 multiply(double scalar) {
        return new Vector2(x * scalar, y * scalar);
    }

    public Vector2 divide(double scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return new Vector2(x / scalar, y / scalar);
    }

    public double magnitude(){
        return Math.sqrt(x*x + y*y);
    }

    public Vector2 normalize(){
        if(magnitude() == 0) return new Vector2(0,0);
        return new Vector2(x/magnitude(), y/magnitude());
    }

    public double dot(Vector2 other){
        return (x*other.x) + (y*other.y);
    }

    public double getX(){return x;}
    public double getY(){return y;}
    public void setX(double x){this.x = x;}
    public void setY(double y){this.y = y;}

}
