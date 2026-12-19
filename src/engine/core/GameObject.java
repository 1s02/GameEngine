package engine.core;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import engine.animation.Animation;
import engine.collision.BoxCollider;
import engine.collision.Collider;
import engine.math.MathUtils;
import engine.math.Vector2;
import engine.collision.AABB;

public abstract class GameObject {
    protected Vector2 position;
    protected Vector2 velocity = new Vector2(0,0);
    protected Vector2 acceleration = new Vector2(0,0);
    protected double width;
    protected double height;
    protected boolean isStatic = false;
    protected Vector2 previousPosition;
    protected boolean onGround = false;
    protected boolean gravityEnabled = true;
    protected double friction = 0.95;
    protected double maxSpeed = 300;
    protected boolean collisionEnabled = true;
    protected boolean isTrigger = false;
    protected Color color = Color.WHITE;
    protected boolean visible = true;
    protected boolean active = true;
    private int layer = 0;
    protected BufferedImage sprite = null;
    protected float opacity = 1.0f;
    protected double rotation = 0;
    protected double scaleX = 1;
    protected double scaleY = 1;
    protected boolean flipX = false;
    protected boolean flipY = false;
    protected Animation animation = null;
    protected HashMap<String, Animation> animations = new HashMap<>();
    protected boolean worldBoundsEnabled = true;
    protected boolean screenSpace = false;
    protected double mass = 1.0;
    protected Vector2 force = new Vector2(0, 0);
    protected double restitution = 0.0;
    protected Collider collider;
    protected boolean viewportCullingEnabled = true;
    private static long renderOrderVersion = 0;


    public GameObject(double x, double y, double width, double height){
        this.width = width;
        this.height = height;
        position = new Vector2(x,y);
        previousPosition = new Vector2(x, y);
        collider = new BoxCollider(this,width,height);
    }

    public void onCollision(GameObject object){
    }

    public abstract void update();
    
    public void render(Graphics g){
        g.setColor(color);
        if(animation != null){
            g.drawImage(animation.getCurrentFrame(),(int)getX(), (int)getY(), (int)(width),(int)height, null);
        }
        else if(sprite != null){
            g.drawImage(sprite, (int)getX(), (int)getY(), (int)(width),(int)height, null);
        }else{
            g.fillRect((int) position.getX(), (int) position.getY(), (int)width, (int)height);}
    };

    public Vector2 getPosition(){return position;}
    public void setPosition(Vector2 position){this.position = position;}

    public Vector2 getVelocity(){return velocity;}
    public void setVelocity(Vector2 velocity){this.velocity = velocity;}

    public Vector2 getAcceleration(){return acceleration;}
    public void setAcceleration(Vector2 acceleration){this.acceleration = acceleration;}

    public double getHeight(){return height;}
    public void setHeight(double height){this.height = height;}

    public double getWidth(){return width;}
    public void setWidth(double width){this.width = width;}

    public boolean isStatic(){return isStatic;}
    public void setStatic(boolean isStatic){this.isStatic = isStatic;}

    public double getX(){return position.getX();}
    public double getY(){return position.getY();}
    public void setX(double x){position.setX(x);}
    public void setY(double y){position.setY(y);}

    public Vector2 getPreviousPosition(){return previousPosition;}
    public void setPreviousPosition(Vector2 previousPosition){this.previousPosition = previousPosition;}

    public boolean getOnGround(){return onGround;}
    public void setOnGround(boolean onGround){this.onGround = onGround;}

    public boolean getGravityEnabled(){return gravityEnabled;}
    public void setGravityEnabled(boolean gravityEnabled){this.gravityEnabled = gravityEnabled;}

    public double getFriction(){return friction;}
    public void setFriction(double friction){this.friction = friction;}

    public double getMaxSpeed(){return maxSpeed;}
    public void setMaxSpeed(double maxSpeed){this.maxSpeed = maxSpeed;}

    public boolean getCollisionEnabled(){return collisionEnabled;}
    public void setCollisionEnabled(boolean collisionEnabled){this.collisionEnabled = collisionEnabled;}

    public boolean getIsTrigger(){return isTrigger;}
    public void setIsTrigger(boolean isTrigger){this.isTrigger = isTrigger;}

    public Color getColor(){return color;}
    public void setColor(Color color){this.color = color;}

    public boolean getVisible(){return visible;}
    public void setVisible(boolean visible){this.visible = visible;}

    public boolean getActive(){return active;}
    public void setActive(boolean active){this.active = active;}

    public int getLayer() {return layer;}
    public void setLayer(int layer) {
        if(this.layer != layer){
            this.layer = layer;
            renderOrderVersion++;
        }
    }
    public static long getRenderOrderVersion(){return renderOrderVersion;}

    public BufferedImage getSprite(){return sprite;}

    public void setSprite(String path) {
        try {
            sprite = ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println("Failed to load sprite: " + path);
        }
    }

    public void setSprite(BufferedImage sprite){
        this.sprite = sprite;
    }

    public float getOpacity(){return opacity;}
    public void setOpacity(float opacity){
        if(opacity >= 0 && opacity <= 1) this.opacity = opacity;
    }

    public double getRotation(){return rotation;}
    public void setRotation(double rotation){this.rotation = rotation;}

    public double getScaleX(){return scaleX;}
    public void setScaleX(double scaleX){this.scaleX = scaleX;}

    public double getScaleY(){return scaleY;}
    public void setScaleY(double scaleY){this.scaleY = scaleY;}
    public void setScale(double scale){
        scaleX = scale;
        scaleY = scale;
    }

    public boolean getFlipX(){return flipX;}
    public void setFlipX(boolean flipX){this.flipX = flipX;}

    public boolean getFlipY(){return flipY;}
    public void setFlipY(boolean flipY){this.flipY = flipY;}

    public Animation getAnimation(){return animation;}
    public void setAnimation(Animation animation){this.animation = animation;}

    public void addAnimation(String name, Animation animation){
        animations.put(name,animation);
    }
    public Animation getAnimation(String name){return animations.get(name);}

    public void playAnimation(String name){
        if(animations.get(name) != null && animations.get(name) != animation){
            animation = animations.get(name);
            animation.reset();
            animation.play();
        };
    }

    public boolean getWorldBoundsEnabled(){return worldBoundsEnabled;}
    public void setWorldBoundsEnabled(boolean worldBoundsEnabled){this.worldBoundsEnabled = worldBoundsEnabled;}

    public boolean getScreenSpace(){return screenSpace;}
    public void setScreenSpace(boolean screenSpace){this.screenSpace = screenSpace;}

    public double getMass(){return mass;}
    public void setMass(double mass){if(mass > 0 && Double.isFinite(mass))this.mass = mass;}

    public double getInverseMass(){return isStatic ? 0 : 1/mass;}

    public Vector2 getForce(){return force;}
    public void applyForce(Vector2 force){if(!isStatic) this.force = this.force.add(force);}
    public void clearForces(){force = new Vector2(0,0);}

    public void applyImpulse(Vector2 impulse){
        if(!isStatic){
            setVelocity(velocity.add(impulse.multiply(getInverseMass())));
        }
    }

    public double getRestitution() {return restitution;}
    public void setRestitution(double restitution) {if(restitution <=1 && restitution >= 0)this.restitution = restitution;}

    public Collider getCollider(){return collider;}
    public void setCollider(Collider collider){
        if (collider == null || collider.getOwner() != this) return;
        this.collider = collider;
    }

    public Vector2 getInterpolatedPosition(double alpha){
        if(!Double.isFinite(alpha)) throw new IllegalArgumentException("Invalid alpha");
        double a = MathUtils.clamp(alpha,0,1);
        return previousPosition.lerp(position, a);
    }

    public void resetInterpolation(){
        previousPosition = position.copy();
    }

    public AABB getRenderBounds(double alpha){
        Vector2 renderPosition = isStatic() ? position : getInterpolatedPosition(alpha);
        double centerX = renderPosition.getX() + width / 2.0;
        double centerY = renderPosition.getY() + height / 2.0;
        double halfWidth = Math.abs(width * scaleX) / 2.0;
        double halfHeight = Math.abs(height * scaleY) / 2.0;

        double extentX = halfWidth;
        double extentY = halfHeight;
        if(rotation != 0){
            double radians = Math.toRadians(rotation);
            double cos = Math.abs(Math.cos(radians));
            double sin = Math.abs(Math.sin(radians));
            extentX = halfWidth * cos + halfHeight * sin;
            extentY = halfWidth * sin + halfHeight * cos;
        }
        return new AABB(centerX - extentX,centerY - extentY,centerX + extentX,centerY + extentY);
    }

    public boolean isViewportCullingEnabled(){return viewportCullingEnabled;}
    public void setViewportCullingEnabled(boolean enabled){viewportCullingEnabled = enabled;}
}
