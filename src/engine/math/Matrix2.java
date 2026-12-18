package engine.math;

public class Matrix2 {
    private final double m00;
    private final double m01;
    private final double m10;
    private final double m11;

    public Matrix2(double m00, double m01, double m10, double m11) {
        this.m00 = m00;
        this.m01 = m01;
        this.m10 = m10;
        this.m11 = m11;
    }
    public static Matrix2 identity(){
        return new Matrix2(1.0,0.0,0.0,1.0);
    }
    public static Matrix2 rotation(double angle){
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Matrix2(cos, -sin, sin, cos);
    }
    public static Matrix2 scale(double sx, double sy){
        return new Matrix2(sx,0,0,sy);
    }
    public Matrix2 add(Matrix2 other){
        return new Matrix2(m00 + other.m00, m01 + other.m01, m10 + other.m10, m11 + other.m11);
    }
    public Matrix2 subtract(Matrix2 other){
        return new Matrix2(m00 - other.m00, m01 - other.m01, m10 - other.m10, m11 - other.m11);
    }
    public Matrix2 multiply(double scalar){
        return new Matrix2(m00*scalar,m01*scalar,m10*scalar,m11*scalar);
    }
    public Vector2 multiply(Vector2 other){
        return new Vector2(m00*other.getX() + m01*other.getY(),m10*other.getX() + m11*other.getY());
    }
    public Matrix2 multiply(Matrix2 other){
        return new Matrix2(m00*other.m00 + m01*other.m10, m00*other.m01 + m01*other.m11, m10*other.m00 + m11*other.m10, m10*other.m01 + m11*other.m11);
    }
    public double determinant(){
        return m00*m11 - m01*m10;
    }
    public Matrix2 transpose(){
        return new Matrix2(m00,m10,m01,m11);
    }
    public Matrix2 inverse(){
        double det = determinant();
        if(!Double.isFinite(det) || Math.abs(det) <= MathUtils.EPSILON) throw new IllegalStateException("Invalid determinant");
        return new Matrix2(m11,-m01,-m10,m00).multiply(1.0/det);
    }
    public boolean isFinite(){
        return Double.isFinite(m00) && Double.isFinite(m01) && Double.isFinite(m10) && Double.isFinite(m11);
    }
    public double getM00(){return m00;}
    public double getM01(){return m01;}
    public double getM10(){return m10;}
    public double getM11(){return m11;}
    @Override
    public String toString(){
        return "([" + m00 + ", " + m01 + "], [" + m10 + ", " + m11 + "])";
    }

}