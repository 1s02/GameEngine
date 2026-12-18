package engine.math;

public class Transform2D {
    private Vector2 position;
    private double rotation;
    private Vector2 scale;

    private Matrix3 cachedMatrix;
    private boolean dirty = true;

    public Transform2D(){
        position = new Vector2(0, 0);
        rotation = 0;
        scale = new Vector2(1, 1);
    }

    public Transform2D(Vector2 position, double rotation, Vector2 scale){
        if(position == null || scale == null || !position.isFinite() || !scale.isFinite() || !Double.isFinite(rotation)){
            throw new IllegalArgumentException("Invalid transformation");
        }
        this.position = position.copy();
        this.rotation = rotation;
        this.scale = scale.copy();
    }

    public Matrix3 getMatrix(){
        if(dirty){
            Matrix3 t = Matrix3.translation(position.getX(), position.getY());
            Matrix3 r = Matrix3.rotation(rotation);
            Matrix3 s = Matrix3.scale(scale.getX(), scale.getY());
            cachedMatrix = t.multiply(r).multiply(s);
            dirty = false;
        }
        return cachedMatrix;
    }

    public Vector2 transformPoint(Vector2 point){
        return getMatrix().transformPoint(point);
    }

    public Vector2 transformDirection(Vector2 direction){
        return getMatrix().transformDirection(direction);
    }

    public Matrix3 getInverseMatrix(){
        return getMatrix().inverse();
    }

    public Vector2 inverseTransformPoint(Vector2 point){
        return getInverseMatrix().transformPoint(point);
    }

    public Vector2 inverseTransformDirection(Vector2 direction){
        return getInverseMatrix().transformDirection(direction);
    }

    public void translate(Vector2 displacement){
        if(displacement == null || !displacement.isFinite()){
            throw new IllegalArgumentException("Invalid displacement");
        }
        setPosition(position.add(displacement));
    }

    public void rotate(double angle){
        setRotation(rotation + angle);
    }

    public void scaleBy(double sx, double sy){
        setScale(new Vector2(scale.getX() * sx, scale.getY() * sy));
    }

    public void reset(){
        position = new Vector2(0, 0);
        rotation = 0;
        scale = new Vector2(1, 1);
        dirty = true;
    }

    public Vector2 getPosition(){
        return position.copy();
    }

    public void setPosition(Vector2 position){
        if(position == null || !position.isFinite()){
            throw new IllegalArgumentException("Invalid position");
        }
        this.position = position.copy();
        dirty = true;
    }

    public double getRotation(){
        return rotation;
    }

    public void setRotation(double rotation){
        if(!Double.isFinite(rotation)){
            throw new IllegalArgumentException("Invalid rotation");
        }
        this.rotation = rotation;
        dirty = true;
    }

    public Vector2 getScale(){
        return scale.copy();
    }

    public void setScale(Vector2 scale){
        if(scale == null || !scale.isFinite()){
            throw new IllegalArgumentException("Invalid scale");
        }
        this.scale = scale.copy();
        dirty = true;
    }

    public Transform2D copy(){
        return new Transform2D(position, rotation, scale);
    }

    public boolean isFinite(){
        return position.isFinite() && scale.isFinite() && Double.isFinite(rotation);
    }

    @Override
    public String toString(){
        return "Transform2D(Position: " + position + ", Rotation: " + rotation + ", Scale: " + scale + ")";
    }
}