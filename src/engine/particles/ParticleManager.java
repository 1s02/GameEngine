package engine.particles;
import java.util.ArrayList;
import java.util.Random;
import java.awt.Color;
import java.awt.Graphics2D;
import engine.math.Vector2;
import engine.collision.AABB;
import java.awt.Composite;
import java.util.ArrayDeque;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.awt.Paint;
import engine.math.MathUtils;

public class ParticleManager {
    private ArrayList<Particle> particles = new ArrayList<>();
    private Random random = new Random();
    private ArrayList<ParticleEmitter> emitters = new ArrayList<>();
    private boolean particleCullingEnabled = true;
    private boolean sharedRenderingEnabled = true;
    private int renderedParticles = 0;
    private int culledParticles = 0;
    private final ArrayDeque<Particle> particlePool = new ArrayDeque<>();
    private final Set<Particle> managedParticles = Collections.newSetFromMap(new IdentityHashMap<>());
    private boolean poolingEnabled = true;
    private int maxPoolSize = 10000;
    private long particlesCreated = 0;
    private long particlesReused = 0;

    public ParticleManager(){}

    public void addParticle(Particle particle){
        if(particle != null) particles.add(particle);
    }

    public void update(double deltaTime){
        for(ParticleEmitter emitter : emitters){
            emitter.update(deltaTime);
        }
        int writeIndex = 0;
        int count = particles.size();
        for(int readIndex = 0; readIndex < count; readIndex++){
            Particle particle = particles.get(readIndex);
            particle.update(deltaTime);
            if(particle.isAlive()){
                particles.set(writeIndex++, particle);
            }else{
                releaseParticle(particle);
            }
        }
        particles.subList(writeIndex, count).clear();
    }

    public void render(Graphics2D g){
        render(g, 1.0);
    }

    
    public void render(Graphics2D g, double alpha){
        render(g, alpha, null);
    }

    public void render(Graphics2D g, double alpha, AABB viewport){
        if(!Double.isFinite(alpha)){throw new IllegalArgumentException("Invalid alpha");}
        alpha = MathUtils.clamp(alpha, 0, 1);
        renderedParticles = 0;
        culledParticles = 0;
        Composite originalComposite = g.getComposite();
        Color originalColor = g.getColor();
        Paint originalPaint = g.getPaint();
        try{
            for(Particle particle : particles){
                double x = particle.getInterpolatedX(alpha);
                double y = particle.getInterpolatedY(alpha);

                if(particleCullingEnabled && !isParticleVisible(particle, x, y, viewport)){culledParticles++;
                    continue;
                }
                if(sharedRenderingEnabled){
                    particle.renderShared(g, x, y);
                }else{
                    particle.render(g, alpha);
                }
                renderedParticles++;
            }
        }finally{
            g.setComposite(originalComposite);
            g.setColor(originalColor);
            g.setPaint(originalPaint);
        }
    }

    public void emitBurst(Vector2 position, Color color,int count, double speed, double size, double lifetime){
        emitBurst(position, color, count, speed, speed, size, lifetime, new Vector2(0, 0));
    }

    public void emitBurst(Vector2 position, Color color, int count,double minSpeed, double maxSpeed,double size, double lifetime,Vector2 acceleration){
        if(!validParameters(position, color, count, minSpeed, size, lifetime) ||!Double.isFinite(maxSpeed) ||maxSpeed < minSpeed ||acceleration == null ||!acceleration.isFinite()){
            return;
        }
        for(int i = 0; i < count; i++){
            double angle = random.nextDouble() * 2 * Math.PI;
            double speed = minSpeed + random.nextDouble() * (maxSpeed - minSpeed);
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            particles.add(acquireParticle(position, vx, vy, color, size, lifetime,acceleration.getX(), acceleration.getY()));
        }
    }

    public void emitDirectional(Vector2 position, Color color, int count,double speed, double size, double lifetime,double direction, double spread){
        if(!validParameters(position, color, count, speed, size, lifetime) ||!Double.isFinite(spread) ||spread < 0 ||spread > 2 * Math.PI ||!Double.isFinite(direction)){
            return;
        }
        for(int i = 0; i < count; i++){
            double angle = direction + (random.nextDouble() - 0.5) * spread;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            particles.add(acquireParticle(position, vx, vy, color, size, lifetime,0, 0));
        }
    }

    private boolean isParticleVisible(Particle particle,double x,double y,AABB viewport){
        if(viewport == null) return true;
        double left = (int)x;
        double top = (int)y;
        double size = (int)particle.getSize();
        return left + size >= viewport.getMinX() && left <= viewport.getMaxX() && top + size >= viewport.getMinY() && top <= viewport.getMaxY();
    }

    private boolean validParameters(Vector2 position, Color color, int count, double speed, double size, double lifetime){
        return position != null && color != null && count > 0 && Double.isFinite(speed) && speed >= 0 && Double.isFinite(size) && size > 0 && Double.isFinite(lifetime) && lifetime > 0;
    }

    private Particle acquireParticle(Vector2 position,double vx,double vy,Color color,double size,double lifetime,double ax,double ay){
        Particle particle = poolingEnabled ? particlePool.pollFirst() : null;
        if(particle == null){particle = new Particle(position,new Vector2(vx, vy),color,size,lifetime);
        particle.setAcceleration(new Vector2(ax, ay));
        particlesCreated++;
        }else{
            particle.reset(position, vx, vy,color, size, lifetime,ax, ay);
            particlesReused++;
        }
        managedParticles.add(particle);
        return particle;
    }

    private void releaseParticle(Particle particle){
        if(!managedParticles.remove(particle)) return;
        if(poolingEnabled && particlePool.size() < maxPoolSize){
            particlePool.addLast(particle);
        }
    }

    public void clear(){
        for(Particle particle : particles){
            releaseParticle(particle);
        }
        particles.clear();
        managedParticles.clear();
        emitters.clear();
        renderedParticles = 0;
        culledParticles = 0;
    }

    public int getParticleCount(){return particles.size();}

    public void addEmitter(ParticleEmitter emitter){
        if(emitter != null && !emitters.contains(emitter)) emitters.add(emitter);
    }
    
    public void removeEmitter(ParticleEmitter emitter){emitters.remove(emitter);}
    public void clearEmitters(){emitters.clear();}
    public int getEmitterCount(){return emitters.size();}
    public boolean isParticleCullingEnabled(){return particleCullingEnabled;}
    public void setParticleCullingEnabled(boolean enabled){particleCullingEnabled = enabled;}
    public boolean isSharedRenderingEnabled(){return sharedRenderingEnabled;}
    public void setSharedRenderingEnabled(boolean enabled){sharedRenderingEnabled = enabled;}
    public int getRenderedParticles(){return renderedParticles;}
    public int getCulledParticles(){return culledParticles;}
    public boolean isPoolingEnabled(){return poolingEnabled;}

    public void setPoolingEnabled(boolean enabled){
        poolingEnabled = enabled;
        if(!enabled){
            particlePool.clear();
        }
    }
    public int getPooledParticleCount(){return particlePool.size();}
    public int getMaxPoolSize(){return maxPoolSize;}

    public void setMaxPoolSize(int max){
        if(max < 0) throw new IllegalArgumentException("Invalid pool size");
        maxPoolSize = max;
        while(particlePool.size() > maxPoolSize){
            particlePool.removeLast();
        }
    }
    public long getParticlesCreated(){
        return particlesCreated;
    }
    public long getParticlesReused(){
        return particlesReused;
    }
    public void clearPool(){
        particlePool.clear();
    }
    public void resetPoolStats(){
        particlesCreated = 0;
        particlesReused = 0;
    }
    
}
