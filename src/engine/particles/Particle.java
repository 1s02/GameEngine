package engine.particles;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import engine.math.Vector2;

public class Particle {
    private Vector2 position;
    private Vector2 velocity;
    private Color color;
    private double size;
    private double lifetime;
    private double maxLifetime;
    private Vector2 acceleration = new Vector2(0, 0);
    
    public Particle(Vector2 position, Vector2 velocity, Color color, double size, double lifetime){
        if (!(lifetime > 0) || !Double.isFinite(lifetime) || !(size > 0) || !Double.isFinite(size)) {
            throw new IllegalArgumentException("Invalid particle properties");
        }
        this.position = new Vector2(position.getX(), position.getY());
        this.velocity = new Vector2(velocity.getX(), velocity.getY());
        this.color = color;
        this.size = size;
        this.lifetime = lifetime;
        maxLifetime = lifetime;
    }

    public void update(double deltaTime){
        velocity = velocity.add(acceleration.multiply(deltaTime));
        position = position.add(velocity.multiply(deltaTime));
        lifetime -= deltaTime;
    }

    public Vector2 getAcceleration(){
    return acceleration;
}

    public void setAcceleration(Vector2 acceleration){
        if(acceleration != null && Double.isFinite(acceleration.getX()) && Double.isFinite(acceleration.getY())){
            this.acceleration = new Vector2(acceleration.getX(), acceleration.getY());
        }
    }

    public boolean isAlive(){return lifetime > 0;}
    public float getOpacity(){return Math.max(0,Math.min(1,(float)(lifetime / maxLifetime)));}

    public void render(Graphics2D g){
        Graphics2D copy = (Graphics2D) g.create();
        copy.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, getOpacity()));
        copy.setColor(color);
        copy.fillOval((int)position.getX(),(int)position.getY(),(int)size,(int)size);
        copy.dispose();
    }

    public Vector2 getPosition() {return position;}
    public Vector2 getVelocity() {return velocity;}
    public Color getColor() {return color;}
    public double getSize() {return size;}
    public double getLifetime() {return lifetime;}
    public double getMaxLifetime() {return maxLifetime;}

    
}
