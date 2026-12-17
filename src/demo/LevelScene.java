package demo;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import engine.animation.Animation;
import engine.assets.SpriteSheet;
import engine.audio.AudioManager;
import engine.collision.BoxCollider;
import engine.core.Engine;
import engine.math.Vector2;
import engine.particles.ParticleEmitter;
import engine.scene.Scene;
import engine.tilemap.TileMap;
import engine.tilemap.TileSet;

public class LevelScene extends Scene {

    public LevelScene(Engine engine){
        super(engine, "level1");
    }

    @Override
    public void onEnter(){
        engine.getCamera().setZoom(1);
        engine.setWorldSize(600, 500);
        engine.setDebugColliders(true);
        engine.setShowStats(true);

        AudioManager audio = engine.getAudioManager();
        audio.setVolume("music", 0.8);
        audio.loopSound("music");

        TestObject player = new TestObject(100, 100,engine.getInputManager(),50, 50, audio, engine.getParticleManager());
        player.setRestitution(0);

        BoxCollider playerCollider = new BoxCollider(player, 20, 42);
        playerCollider.setOffset(new Vector2(18, 3));
        player.setCollider(playerCollider);

        try {
            BufferedImage image = engine.getAssetManager().loadImage("src/sprite.png");
            SpriteSheet sheet = new SpriteSheet(image);
            int frameWidth = image.getWidth() / 8;
            int frameHeight = image.getHeight() / 3;

            BufferedImage[] idleFrames = sheet.getFrames(0, 8, frameWidth, frameHeight);
            BufferedImage[] walkFrames = sheet.getFrames(1, 8, frameWidth, frameHeight);
            BufferedImage[] jumpFrames = sheet.getFrames(2, 8, frameWidth, frameHeight);

            player.addAnimation("idle", new Animation(idleFrames, 8));
            player.addAnimation("walk", new Animation(walkFrames, 8));
            player.addAnimation("jump", new Animation(jumpFrames, 8));
            player.playAnimation("idle");

        } catch(IOException e){e.printStackTrace();}

        TileSet tileSet = new TileSet();

        try {
            tileSet.addTile(1, engine.getAssetManager().loadImage("src/tiles/grass.png"), true);
            tileSet.addTile(2, engine.getAssetManager().loadImage("src/tiles/dirt.png"), true);
            tileSet.addTile(3, engine.getAssetManager().loadImage("src/tiles/stone.png"), true);
        } catch(IOException e){
            e.printStackTrace();
        }
        TileMap map = new TileMap(16, 30, 32, tileSet);
        for(int column = 0; column < map.getColumns(); column++){
            map.setTile(14, column, 1);
            map.setTile(15, column, 2);
        }
        for(int column = 5; column < 9; column++){
            map.setTile(10, column, 3);
        }
        engine.setTileMap(map);
        map.generateColliders(engine);

        PhysicsBox a = new PhysicsBox(100, 400, 50, 50);
        PhysicsBox b = new PhysicsBox(300, 400, 50, 50);

        a.setMass(1);
        b.setMass(1);

        a.setRestitution(1);
        b.setRestitution(1);

        a.setMaxSpeed(300);
        b.setMaxSpeed(300);

        a.setVelocity(new Vector2(300, 0));

        engine.addObject(a);
        engine.addObject(b);

        ParticleEmitter fire = new ParticleEmitter(engine.getParticleManager(),new Vector2(250, 200),Color.ORANGE,30,100,5,1.5,Math.toRadians(270),Math.toRadians(40));
        engine.getParticleManager().addEmitter(fire);

        PhysicsBall ball = new PhysicsBall(350, 100, 30);
        PhysicsBall ball2 = new PhysicsBall(450, 100, 25);
        for(int i = 0; i < 1000; i++){
            PhysicsBall ball1 = new PhysicsBall(150, 200, 5);
            ball1.setColor(Color.CYAN);
            ball1.setMaxSpeed(300);
            ball1.setVelocity(new Vector2(180, 0));
            ball1.setGravityEnabled(true);
            ball1.setMass(0.2);
            engine.addObject(ball1);
        }

        ball.setMaxSpeed(300);
        ball2.setMaxSpeed(300);

        ball.setVelocity(new Vector2(180, 0));
        ball2.setVelocity(new Vector2(-180, 0));

        engine.addObject(ball);
        engine.addObject(ball2);

        engine.addObject(new Coin(150, 420, 20, 20, engine));
        engine.addObject(new Coin(250, 220, 20, 20, engine));
        engine.addObject(new Coin(350, 320, 20, 20, engine));
        engine.addObject(new Coin(450, 320, 20, 20, engine));

        ScoreHUD scoreHUD = new ScoreHUD(player);

        HealthHUD healthHUD = new HealthHUD(player);
        healthHUD.setShowText(true);

        engine.addObject(scoreHUD);
        engine.addObject(healthHUD);

        engine.getCamera().setTarget(player);

        engine.addObject(player);
    }

    @Override
    public void update(){
        if(engine.getInputManager().isActionJustPressed("back")){
            engine.getSceneManager().switchScene("menu");
        }
    }

    @Override
    public void onExit(){
        engine.getAudioManager().stopSound("music");
    }

    private BufferedImage createTileImage(Color color){
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 32, 32);
        g.dispose();
        return image;
    }
}