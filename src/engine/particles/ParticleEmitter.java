package engine.particles;
import java.awt.Color;

import engine.math.Vector2;

public class ParticleEmitter {
    private ParticleManager particleManager;
    private Vector2 position;
    private Color color;
    private double emissionRate;
    private double accumulator = 0;
    private double speed;
    private double size;
    private double lifetime;
    private double direction;
    private double spread;
    private boolean active = true;

    public ParticleEmitter(ParticleManager particleManager, Vector2 position, Color color, double emissionRate, double speed, double size, double lifetime, double direction, double spread){
        if(particleManager == null || position == null || color == null || !Double.isFinite(emissionRate) || emissionRate < 0 || !Double.isFinite(speed) || speed < 0 || !Double.isFinite(direction) || !Double.isFinite(spread) || spread < 0 || spread > 2 * Math.PI){
            throw new IllegalArgumentException("Invalid emitter properties");
        }
        if(!Double.isFinite(lifetime) || lifetime <= 0 || !Double.isFinite(size) || size <= 0){
            throw new IllegalArgumentException("Invalid particle properties");
        }   
        this.particleManager = particleManager;
        this.position = new Vector2(position.getX(), position.getY());
        this.color = color;
        this.emissionRate = emissionRate;
        this.speed = speed;
        this.size = size;
        this.lifetime = lifetime;
        this.direction = direction;
        this.spread = spread;
    }
    
    public void update(double deltaTime){
        if(!active) return;
        if(!Double.isFinite(deltaTime) || deltaTime < 0){throw new IllegalArgumentException("Invalid delta time");}
        accumulator += emissionRate * deltaTime;
        int count = (int)accumulator;
        if(count > 0){
            particleManager.emitDirectional(position,color,count,speed,size,lifetime,direction,spread);
            accumulator -= count;
        }
    }

    public void start(){active = true;}
    public void stop(){active = false; accumulator = 0;}
    public boolean isActive(){return active;}
    public Vector2 getPosition(){return position;}
    public void setPosition(Vector2 position){
        if(position != null){
            this.position = new Vector2(position.getX(), position.getY());
        }
    }
    public double getEmissionRate(){return emissionRate;}
    public void setEmissionRate(double emissionRate){
        if(Double.isFinite(emissionRate) && emissionRate >= 0){
            this.emissionRate = emissionRate;
        }
    }
}
