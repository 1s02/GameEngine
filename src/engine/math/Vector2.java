package engine.math;

public class Vector2 {
    private double x;
    private double y;
    public Vector2(double x, double y){
        this.x = x;
        this.y = y;
    }

    public Vector2 add(Vector2 other){return new Vector2(x + other.x, y + other.y);}
    public Vector2 subtract(Vector2 other){return new Vector2(x - other.x , y - other.y);}
    public Vector2 multiply(double scalar) {return new Vector2(x * scalar, y * scalar);}
    public Vector2 divide(double scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return new Vector2(x / scalar, y / scalar);
    }

    public double magnitude(){return Math.hypot(x,y);}

    public Vector2 normalize(){
        double magnitude = magnitude();
        if(magnitude == 0) return new Vector2(0,0);
        return new Vector2(x/magnitude, y/magnitude);
    }

    public double dot(Vector2 other){return (x*other.x) + (y*other.y);}

    public double magnitudeSquared(){return x*x + y*y;}

    public Vector2 copy(){return new Vector2(x, y);}

    public Vector2 negate(){return new Vector2(-x,-y);}

    public boolean isZero(){return x == 0 && y == 0;}
    
    public boolean isFinite(){return Double.isFinite(x) && Double.isFinite(y);}

    public double cross(Vector2 other){return (x*other.getY()) - (other.getX()*y);}
    
    public Vector2 perpendicular(){return new Vector2(-y,x);}

    public Vector2 rotate(double angle){
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vector2(x * cos - y * sin, x * sin + y * cos);
    }

    public double angle(){return Math.atan2(y,x);}

    public double angleBetween(Vector2 other){
        if(isZero() || other.isZero()) return 0;
        return Math.acos(Math.min(1,Math.max(-1,dot(other) / (magnitude() * other.magnitude()))));
    }

    public Vector2 project(Vector2 other){
        if(other.isZero()) return new Vector2(0,0);
        return other.multiply(dot(other) / other.dot(other));
    }

    public Vector2 reflect(Vector2 normal){
        if(normal.isZero()) throw new IllegalArgumentException("Normal can't be zero");
        Vector2 n = normal.normalize();
        return this.subtract(n.multiply(dot(n)).multiply(2));
    }

    public double distance(Vector2 other){return Math.hypot(other.getX() - x,other.getY() - y);}

    public double distanceSquared(Vector2 other){
        double dx = other.x - x;
        double dy = other.y - y;
        return dx * dx + dy * dy;
    }

    public Vector2 lerp(Vector2 other, double t){
        return new Vector2(x + (other.getX() - x) * t, y + (other.getY() - y) * t);
    }

    @Override
    public String toString(){
        return "Vector2(" +getX()+","+getY()+")";
    }

    public double getX(){return x;}
    public double getY(){return y;}
    public void setX(double x){this.x = x;}
    public void setY(double y){this.y = y;}

}
