package engine.math;

public class Matrix3 {
    private final double m00, m01, m02;
    private final double m10, m11, m12;
    private final double m20, m21, m22;

    public Matrix3(double m00, double m01, double m02,double m10, double m11, double m12,double m20, double m21, double m22){
        this.m00 = m00;
        this.m01 = m01;
        this.m02 = m02;
        this.m10 = m10;
        this.m11 = m11;
        this.m12 = m12;
        this.m20 = m20;
        this.m21 = m21;
        this.m22 = m22;
    }

    public static Matrix3 identity(){
        return new Matrix3(1, 0, 0, 0, 1, 0, 0, 0, 1);
    }

    public static Matrix3 translation(double x, double y){
        return new Matrix3(1,0,x,0,1,y,0,0,1);
    }
    public static Matrix3 rotation(double angle){
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Matrix3(cos,-sin,0,sin,cos,0,0,0,1);
    }
    public static Matrix3 scale(double sx, double sy){
        return new Matrix3(sx,0,0,0,sy,0,0,0,1);
    }
    public Vector2 transformPoint(Vector2 point){
        double x = m00*point.getX() + m01*point.getY() + m02;
        double y = m10*point.getX() + m11*point.getY() + m12;
        double w = m20*point.getX() + m21*point.getY() + m22;
        if(!Double.isFinite(w) || Math.abs(w) <= MathUtils.EPSILON) throw new IllegalStateException("invalid w");
        return new Vector2(x/w , y/w);
    }

    public Vector2 transformDirection(Vector2 direction){
        double x = m00*direction.getX() + m01*direction.getY();
        double y = m10*direction.getX() + m11*direction.getY();
        return new Vector2(x,y);
    }
    public Matrix3 add(Matrix3 other){
        return new Matrix3(m00 + other.m00, m01 + other.m01, m02 + other.m02, m10 + other.m10, m11 + other.m11, m12 + other.m12, m20 + other.m20, m21 + other.m21, m22 + other.m22);
    }
    public Matrix3 subtract(Matrix3 other){
        return new Matrix3(m00 - other.m00, m01 - other.m01, m02 - other.m02, m10 - other.m10, m11 - other.m11, m12 - other.m12, m20 - other.m20, m21 - other.m21, m22 - other.m22);
    }
    public Matrix3 multiply(double scalar){
        return new Matrix3(m00*scalar,m01*scalar,m02*scalar,m10*scalar,m11*scalar,m12*scalar,m20*scalar,m21*scalar,m22*scalar);
    }
    public Matrix3 multiply(Matrix3 other){
        double c00 = m00 * other.m00 + m01 * other.m10 + m02 * other.m20;
        double c01 = m00 * other.m01 + m01 * other.m11 + m02 * other.m21;
        double c02 = m00 * other.m02 + m01 * other.m12 + m02 * other.m22;
        double c10 = m10 * other.m00 + m11 * other.m10 + m12 * other.m20;
        double c11 = m10 * other.m01 + m11 * other.m11 + m12 * other.m21;
        double c12 = m10 * other.m02 + m11 * other.m12 + m12 * other.m22;
        double c20 = m20 * other.m00 + m21 * other.m10 + m22 * other.m20;
        double c21 = m20 * other.m01 + m21 * other.m11 + m22 * other.m21;
        double c22 = m20 * other.m02 + m21 * other.m12 + m22 * other.m22;
        return new Matrix3(c00, c01, c02, c10, c11, c12, c20, c21, c22);
    }
    public double determinant(){
        return  m00 * (m11 * m22 - m12 * m21) - m01 * (m10 * m22 - m12 * m20) + m02 * (m10 * m21 - m11 * m20);
    }
    public Matrix3 transpose(){
        return new Matrix3(m00, m10, m20, m01,m11,m21,m02,m12,m22);
    }
    public Matrix3 inverse(){
        double det = determinant();
        if(Math.abs(det) <= MathUtils.EPSILON || !Double.isFinite(det)) throw new IllegalStateException("Invalid determinant");
        double c00 = (m11 * m22 - m12 * m21);
        double c01 = (m02 * m21 - m01 * m22);
        double c02 = (m01 * m12 - m02 * m11);
        double c10 = (m12 * m20 - m10 * m22);
        double c11 = (m00 * m22 - m02 * m20);
        double c12 = (m02 * m10 - m00 * m12);
        double c20 = (m10 * m21 - m11 * m20);
        double c21 = (m01 * m20 - m00 * m21);
        double c22 = (m00 * m11 - m01 * m10);
        return new Matrix3(c00, c01, c02, c10, c11, c12, c20, c21, c22).multiply(1/det);
    }

    public boolean isFinite(){
        return (Double.isFinite(m00) && Double.isFinite(m01) && Double.isFinite(m02) && Double.isFinite(m10) && Double.isFinite(m11) && Double.isFinite(m12) && Double.isFinite(m20) && Double.isFinite(m21) && Double.isFinite(m22));
    }

    public double getM00() {return m00;}
    public double getM01() {return m01;}
    public double getM02() {return m02;}
    public double getM10() {return m10;}
    public double getM11() {return m11;}
    public double getM12() {return m12;}
    public double getM20() {return m20;}
    public double getM21() {return m21;}
    public double getM22() {return m22;}

    @Override
    public String toString(){
        return "([" + m00 + ", " + m01 + ", " + m02 + "], [" + m10 + ", " + m11 + ", " + m12 + "], [" + m20 + ", " + m21 + ", " + m22 + "])";
    }
}