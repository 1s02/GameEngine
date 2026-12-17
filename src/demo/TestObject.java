package demo;
import java.awt.Color;
import java.awt.Graphics;

import engine.audio.AudioManager;
import engine.core.GameObject;
import engine.input.InputManager;
import engine.math.Vector2;
import engine.particles.ParticleManager;

public class TestObject extends GameObject {

    private InputManager im;
    private int score = 0;
    private double health = 100;
    private double maxHealth = 100;
    private int damageCooldown = 60;
    private int damageCounter = 0;
    private Vector2 spawnPosition;
    private AudioManager audioManager;
    private ParticleManager particleManager;


    public TestObject(double x, double y, InputManager im,  double width, double height,  AudioManager audioManager,ParticleManager particleManager) {
        super(x, y, width, height);
        this.im = im;
        this.color = Color.BLUE;
        spawnPosition = new Vector2(x,y);
        this.audioManager = audioManager;
        this.particleManager = particleManager;
    }

    @Override 
    public void onCollision(GameObject object){
        if(object instanceof Coin){
            score++;
            audioManager.playSound("coin");
            particleManager.emitBurst(new Vector2(object.getX() + object.getWidth()/2,object.getY() + object.getHeight()/2),Color.YELLOW, 20, 50.0,150.0, 5.0, 0.8, new Vector2(0,300));
        }
    }

    @Override
    public void update() {
        if(isDead())respawn();
        
        if(damageCounter > 0) damageCounter -= 1;
        if(damageCounter > 0){
            if((damageCounter/5) %2 == 0)setOpacity(0.3f);
            else setOpacity(1.0f);
        }
        else{setOpacity(1.0f);}
        acceleration = new Vector2(0, 0);
        if (im.isActionPressed("moveLeft")){
            acceleration = acceleration.add(new Vector2(-1, 0));
            setFlipX(true);
        }
        if (im.isActionPressed("moveRight")){
            acceleration = acceleration.add(new Vector2(1, 0));
            setFlipX(false);
        }
        if (im.isActionPressed("jump") && onGround) {
            velocity.setY(-600);
            onGround = false;
            audioManager.playSound("jump");
            particleManager.emitBurst(new Vector2(getX() + width/2,getY()+height),Color.LIGHT_GRAY,12,80,4,0.4);
        }
        if (!onGround) {
            playAnimation("jump");
        } else if (Math.abs(velocity.getX()) > 0.6) {
            playAnimation("walk");
        } else {
            playAnimation("idle");
        }
        
        acceleration = acceleration.normalize().multiply(720);
    }

    @Override
    public void render(Graphics g) {super.render(g);}
    public int getScore(){return score;}
    public double getHealth(){return health;}
    public double getMaxHealth(){return maxHealth;}

    public void takeDamage(double damage){
        if(damage>0 && damageCounter == 0){
            health = Math.max(0,health - damage);
            damageCounter = damageCooldown;
            audioManager.playSound("damage");
            particleManager.emitBurst(new Vector2(getX() + width/2, getY() + height/2),Color.RED, 15, 120, 4, 0.5);
        }
    }

    public void heal(double heal){if(heal > 0) health = Math.min(maxHealth,health + heal);}

    public boolean isDead(){return health <= 0;}

    public void respawn(){
        health = maxHealth;
        setPosition(new Vector2(spawnPosition.getX(), spawnPosition.getY()));
        setVelocity(new Vector2(0,0));
        setAcceleration(new Vector2(0,0));
        damageCounter = 0;
        setOpacity(1.0f);
        setOnGround(false);
    }

    
}