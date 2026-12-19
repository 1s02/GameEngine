package engine.particles;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import engine.math.MathUtils;
import engine.math.Vector2;


public class Particle {
    private Vector2 position;
    private Vector2 velocity;
    private Color color;
    private double size;
    private double lifetime;
    private double maxLifetime;
    private Vector2 acceleration = new Vector2(0, 0);
    private Vector2 previousPosition;
    
    public Particle(Vector2 position, Vector2 velocity, Color color, double size, double lifetime){
        if (!(lifetime > 0) || !Double.isFinite(lifetime) || !(size > 0) || !Double.isFinite(size)) {
            throw new IllegalArgumentException("Invalid particle properties");
        }
        this.position = new Vector2(position.getX(), position.getY());
        previousPosition = new Vector2(position.getX(),position.getY());
        this.velocity = new Vector2(velocity.getX(), velocity.getY());
        this.color = color;
        this.size = size;
        this.lifetime = lifetime;
        maxLifetime = lifetime;
    }

    public void update(double deltaTime){
        previousPosition.setX(position.getX());
        previousPosition.setY(position.getY());
        velocity = new Vector2(velocity.getX() + acceleration.getX() * deltaTime,velocity.getY() + acceleration.getY() * deltaTime);
        position = new Vector2(position.getX() + velocity.getX() * deltaTime,position.getY() + velocity.getY() * deltaTime);
        lifetime -= deltaTime;
    }

    double getInterpolatedX(double alpha){
        return MathUtils.lerp(previousPosition.getX(),position.getX(),alpha);
    }

    double getInterpolatedY(double alpha){
        return MathUtils.lerp(previousPosition.getY(),position.getY(),alpha);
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
        render(g, 1.0);
    }

    public void render(Graphics2D g, double alpha){
        Vector2 renderPosition = getInterpolatedPosition(alpha);
        Graphics2D copy = (Graphics2D) g.create();
        try{
            renderShared(copy, renderPosition);
        }finally{
            copy.dispose();
        }
    }

    public Vector2 getInterpolatedPosition(double alpha){
        if(!Double.isFinite(alpha)) throw new IllegalArgumentException("Invalid alpha");
        double a = MathUtils.clamp(alpha,0,1);
        return previousPosition.lerp(position, a);
    }

    public void renderShared(Graphics2D g, Vector2 renderPosition){
    renderShared(
        g,
        renderPosition.getX(),
        renderPosition.getY()
    );
}

    void renderShared(Graphics2D g, double x, double y){
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, getOpacity()));
        g.setColor(color);
        g.fillOval((int)x,(int)y,(int)size,(int)size);
    }

    void reset(Vector2 position, double vx, double vy,Color color, double size, double lifetime,double ax, double ay){
        if(!Double.isFinite(lifetime) || lifetime <= 0 ||!Double.isFinite(size) || size <= 0){
            throw new IllegalArgumentException("Invalid particle properties");        
        }
        this.position.setX(position.getX());
        this.position.setY(position.getY());
        previousPosition.setX(position.getX());
        previousPosition.setY(position.getY());
        velocity.setX(vx);
        velocity.setY(vy);
        acceleration.setX(ax);
        acceleration.setY(ay);
        this.color = color;
        this.size = size;
        this.lifetime = lifetime;
        this.maxLifetime = lifetime;
    }

    public Vector2 getPosition() {return position;}
    public Vector2 getVelocity() {return velocity;}
    public Color getColor() {return color;}
    public double getSize() {return size;}
    public double getLifetime() {return lifetime;}
    public double getMaxLifetime() {return maxLifetime;}

    
}
