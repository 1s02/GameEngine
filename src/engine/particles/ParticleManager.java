package engine.particles;
import java.util.ArrayList;
import java.util.Random;
import java.awt.Color;
import java.awt.Graphics2D;
import engine.math.Vector2;

public class ParticleManager {
    private ArrayList<Particle> particles = new ArrayList<>();
    private Random random = new Random();
    private ArrayList<ParticleEmitter> emitters = new ArrayList<>();

    public ParticleManager(){}

    public void addParticle(Particle particle){
        if(particle != null) particles.add(particle);
    }

    public void update(double deltaTime){
        for(ParticleEmitter emitter: emitters){
            emitter.update(deltaTime);
        }
        for(Particle particle: particles){
            particle.update(deltaTime);
        }
        particles.removeIf(particle -> !particle.isAlive());
    }

    public void render(Graphics2D g){
        for(Particle particle: particles){
            particle.render(g);
        }
    }

    public void emitBurst(Vector2 position, Color color,int count, double speed, double size, double lifetime){
        emitBurst(position, color, count, speed, speed, size, lifetime, new Vector2(0, 0));
    }

    public void emitBurst(Vector2 position, Color color, int count, double minSpeed, double maxSpeed, double size, double lifetime, Vector2 acceleration){
        if(!validParameters(position, color, count, minSpeed, size, lifetime) || !Double.isFinite(maxSpeed) || maxSpeed < minSpeed || acceleration == null || !Double.isFinite(acceleration.getX()) ||!Double.isFinite(acceleration.getY())) return;
        for(int i = 0; i < count; i++){
            double angle = random.nextDouble() * 2 * Math.PI;
            double speed = minSpeed + random.nextDouble() * (maxSpeed - minSpeed);
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            Particle particle = new Particle(position, new Vector2(vx, vy), color, size, lifetime);
            particle.setAcceleration(acceleration);
            addParticle(particle);
        }
    }

    public void emitDirectional(Vector2 position, Color color, int count, double speed, double size, double lifetime, double direction, double spread){
        if(!validParameters(position, color, count, speed, size, lifetime) || !Double.isFinite(spread) || spread < 0 || spread > 2 * Math.PI || !Double.isFinite(direction)) return;
        for(int i = 0; i < count; i++){
            double angle = direction + (random.nextDouble() - 0.5) * spread;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            addParticle(new Particle(position, new Vector2(vx, vy),color, size, lifetime));
        }
    }

    private boolean validParameters(Vector2 position, Color color, int count, double speed, double size, double lifetime){
        return position != null && color != null && count > 0 && Double.isFinite(speed) && speed >= 0 && Double.isFinite(size) && size > 0 && Double.isFinite(lifetime) && lifetime > 0;
    }

    public void clear(){
        particles.clear();
        emitters.clear();
    }
    public int getParticleCount(){return particles.size();}

    public void addEmitter(ParticleEmitter emitter){
        if(emitter != null && !emitters.contains(emitter)) emitters.add(emitter);
    }
    public void removeEmitter(ParticleEmitter emitter){emitters.remove(emitter);}
    public void clearEmitters(){emitters.clear();}
    public int getEmitterCount(){return emitters.size();}
}
