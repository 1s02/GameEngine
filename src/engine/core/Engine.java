package engine.core;
import javax.swing.*;

import java.util.ArrayList;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import engine.debug.PerformanceProfiler;
import engine.assets.AssetManager;
import engine.audio.AudioManager;
import engine.input.InputManager;
import engine.math.Vector2;
import engine.particles.ParticleManager;
import engine.physics.PhysicsEngine;
import engine.rendering.Camera;
import engine.rendering.Renderer;
import engine.scene.SceneManager;
import engine.tilemap.TileMap;

public class Engine{
    private JFrame window = new JFrame();
    private Renderer renderer;
    private String title;
    private Timer timer = new Timer(16, e->{
        update();
        renderer.repaint();
    });
    private ArrayList<GameObject> gameObjects = new ArrayList<>();
    private InputManager im = new InputManager();
    private PhysicsEngine pe = new PhysicsEngine();
    private ArrayList<GameObject> objectsToRemove = new ArrayList<>();
    private ArrayList<GameObject> objectsToAdd = new ArrayList<>();
    private AssetManager assetManager = new AssetManager();
    private Camera camera = new Camera();
    private double worldWidth;
    private double worldHeight;
    private long lastTime;
    private double deltaTime;
    private final double fixedTimeStep = 1.0 / 60.0;
    private double accumulator = 0;
    private int updateCounter = 0;
    private int ups = 0;
    private double statsTimer = 0;
    private boolean showStats = false;
    private boolean paused = false;
    private AudioManager audioManager = new AudioManager();
    private SceneManager sceneManager = new SceneManager(this);
    private ParticleManager particleManager = new ParticleManager();
    private TileMap tileMap;
    private final PerformanceProfiler profiler = new PerformanceProfiler();
    

    public Engine(String title, int width, int height) {
        this.title = title;
        renderer = new Renderer(width, height, gameObjects,camera, particleManager);
        renderer.setFocusable(true);
        renderer.addKeyListener(im);
        renderer.addMouseListener(im);
        renderer.addMouseMotionListener(im);
        window.setTitle(title);
        window.setResizable(false);
        window.add(renderer);
        window.pack();
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        window.addWindowListener(new WindowAdapter(){
        @Override
            public void windowClosing(WindowEvent e){
                stop();
            }
        });
        window.setLocationRelativeTo(null);
        worldWidth = width;
        worldHeight = height;
    }

    private void fixedUpdate(){
        profiler.start("fixedUpdate");
        profiler.start("scene");

        sceneManager.processSceneTransition();
        for(GameObject object : objectsToAdd){
            gameObjects.add(object);
        }

        objectsToAdd.clear();
        sceneManager.update();
        profiler.end("scene");
        profiler.start("objects");

        for(GameObject object : gameObjects){
            if(!object.getActive()) continue;
            object.setPreviousPosition(new Vector2(object.getX(), object.getY()));
            object.update();
            if(object.getAnimation() != null){
                object.getAnimation().update();
            }
            pe.update(object, worldHeight, worldWidth, fixedTimeStep);
        }
        profiler.end("objects");

        profiler.start("collisions");
        pe.handleCollisions(gameObjects);
        profiler.end("collisions");
        profiler.start("particles");
        particleManager.update(fixedTimeStep);
        profiler.end("particles");

        for(GameObject object : objectsToRemove){
            gameObjects.remove(object);
        }
        objectsToRemove.clear();
        profiler.start("camera");
        GameObject target = camera.getTarget();
        if(target != null && target.getActive() && gameObjects.contains(target)){
            camera.follow(target,renderer.getWidth(),renderer.getHeight());
        }
        camera.clampToWorld(worldWidth,worldHeight,renderer.getWidth(),renderer.getHeight());
        profiler.end("camera");
        updateCounter++;
        profiler.start("input");
        im.resetJustPressed();
        profiler.end("input");
        profiler.end("fixedUpdate");
    }
 

    public void update(){
        if(im.consumeActionJustPressed("pause")) togglePause();
        long currentTime = System.nanoTime();
        double elapsedTime = (currentTime - lastTime) / 1_000_000_000.0;
        deltaTime = Math.min(0.25,elapsedTime);
        lastTime = currentTime;
        if(paused) accumulator = 0;
        else{
            accumulator += deltaTime;
            while(accumulator >= fixedTimeStep){
                fixedUpdate();
                accumulator -= fixedTimeStep;
            }
        }
        statsTimer += elapsedTime;
        if(statsTimer >= 1){
            ups = (int)Math.round(updateCounter / statsTimer);
            renderer.calculateFPS(statsTimer);
            updateCounter = 0;
            statsTimer = 0;
            if(showStats){
                window.setTitle(title + " | FPS: " + getFPS() + " | UPS: " + getUPS() + " | Objects: " + gameObjects.size());
                if(profiler.isEnabled()){
                    System.out.printf("Update: %.3f ms | Objects: %.3f ms | " + "Collisions: %.3f ms | Particles: %.3f ms | " + "Scene: %.3f ms | Camera: %.3f ms | " + "Input: %.3f ms%n", profiler.getTimeMillis("fixedUpdate"),profiler.getTimeMillis("objects"),profiler.getTimeMillis("collisions"),profiler.getTimeMillis("particles"),profiler.getTimeMillis("scene"),profiler.getTimeMillis("camera"),profiler.getTimeMillis("input"));
                    System.out.printf("Pairs: %d | Filtered: %d | Checks: %d | " + "Detected: %d | Resolved: %d%n",pe.getPotentialPairs(),pe.getFilteredPairs(),pe.getCollisionChecks(),pe.getCollisionsDetected(),pe.getCollisionsResolved());
                    System.out.printf("Spatial Hash: %s | Cell Size: %.1f | Cells: %d | Candidates: %d%n",pe.isSpatialHashEnabled() ? "ON" : "OFF",pe.getSpatialCellSize(),pe.getOccupiedCells(),pe.getBroadPhaseCandidates());                
                }
            }
        }
    } 

    public void start() {
        window.setVisible(true);
        renderer.requestFocusInWindow();
        accumulator = 0;
        lastTime = System.nanoTime();
        timer.start();
    }

    public void clearObjects(){
        objectsToRemove.addAll(gameObjects);
        objectsToAdd.clear();
    }

    public void setWorldSize(double width, double height){
        if(width > 0 && height > 0){
        worldWidth = width;
        worldHeight = height;
        }
    }

    public void setShowStats(boolean showStats){
        this.showStats = showStats;
        if (!showStats) window.setTitle(title);
    }

    public void clearObjectsImmediately(){
        gameObjects.clear();
        objectsToAdd.clear();
        objectsToRemove.clear();
        particleManager.clear();
        setTileMap(null);
    }

    public void stop(){
        timer.stop();
        audioManager.clearSounds();
        clearObjectsImmediately();
        camera.setTarget(null);
        window.dispose();
    }

    public void pause(){paused = true;}
    public void resume(){paused = false;}
    public boolean isPaused(){return paused;}
    public void togglePause(){paused = !paused;}

    public void setDebugColliders(boolean enabled) {renderer.setDebugColliders(enabled);}
    public double getDeltaTime(){return deltaTime;}
    public int getUPS(){return ups;}
    public int getFPS(){return renderer.getFPS();}
    public Camera getCamera(){return camera;}
    public double getWorldWidth(){return worldWidth;}
    public double getWorldHeight(){return worldHeight;}
    public InputManager getInputManager(){return im;}
    public void addObject(GameObject object){objectsToAdd.add(object);}
    public void removeObject(GameObject object){objectsToRemove.add(object);}
    public PhysicsEngine getPhysicsEngine(){return pe;}
    public AssetManager getAssetManager(){return assetManager;}
    public AudioManager getAudioManager(){return audioManager;}
    public SceneManager getSceneManager(){return sceneManager;}
    public ParticleManager getParticleManager(){return particleManager;}
    public TileMap getTileMap(){return tileMap;}
    public void setTileMap(TileMap tileMap){
        this.tileMap = tileMap;
        renderer.setTileMap(tileMap);
        if(tileMap != null) setWorldSize(tileMap.getWorldWidth(), tileMap.getWorldHeight());
    }
    public PerformanceProfiler getProfiler(){return profiler;}
}
