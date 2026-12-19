package engine.core;
import javax.swing.*;

import java.util.ArrayList;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import engine.debug.PerformanceProfiler;
import engine.assets.AssetManager;
import engine.audio.AudioManager;
import engine.input.InputManager;
import engine.math.MathUtils;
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
    private int maxFixedUpdatesPerFrame = 5;
    private int fixedUpdatesThisFrame = 0;
    private long droppedFixedUpdates = 0;
    private double droppedSimulationTime = 0;
    private double interpolationAlpha = 0;
    private boolean interpolationEnabled = true;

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
        renderer.setProfiler(profiler);
    }

    private void fixedUpdate(){
        camera.savePreviousPosition();
        profiler.start("fixedUpdate");
        profiler.start("scene");

        sceneManager.processSceneTransition();
        if(!objectsToAdd.isEmpty()){
            renderer.invalidateRenderOrder();
        }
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

        if(!objectsToRemove.isEmpty()){
            renderer.invalidateRenderOrder();
        }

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
        fixedUpdatesThisFrame = 0;
        if(paused) accumulator = 0;
        else{
            accumulator += deltaTime;
            while(accumulator >= fixedTimeStep && fixedUpdatesThisFrame < maxFixedUpdatesPerFrame){
                fixedUpdate();
                accumulator -= fixedTimeStep;
                fixedUpdatesThisFrame++;
            }
            long dropped = (long)(accumulator / fixedTimeStep);
            double droppedTime = dropped * fixedTimeStep;
            droppedFixedUpdates += dropped;
            droppedSimulationTime += droppedTime;
            accumulator -= droppedTime;
        }
        if(paused || !interpolationEnabled) interpolationAlpha = 1;
        else interpolationAlpha = MathUtils.clamp(accumulator/fixedTimeStep,0,1);
        renderer.setInterpolationAlpha(interpolationAlpha);
        camera.updateRenderPosition(interpolationAlpha);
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
                    System.out.printf("Fixed Updates: %d/%d | Dropped: %d | Dropped Time: %.3f s%n",fixedUpdatesThisFrame,maxFixedUpdatesPerFrame,droppedFixedUpdates,droppedSimulationTime);                
                    System.out.printf("Viewport Culling: %s | Rendered: %d | Culled: %d%n",renderer.isViewportCullingEnabled() ? "ON" : "OFF",renderer.getRenderedObjects(),renderer.getCulledObjects());
                    System.out.printf("Render: %.3f ms | Tiles: %.3f ms | Sort: %.3f ms | " +"World: %.3f ms | Particles: %.3f ms | " +"UI: %.3f ms | Debug: %.3f ms%n",profiler.getTimeMillis("render"),profiler.getTimeMillis("renderTiles"),profiler.getTimeMillis("renderSort"),profiler.getTimeMillis("renderWorld"),profiler.getTimeMillis("renderParticles"),profiler.getTimeMillis("renderUI"),profiler.getTimeMillis("renderDebug"));
                    System.out.printf("Render Cache: %s | Rebuilds: %d%n",renderer.isRenderOrderCachingEnabled() ? "ON" : "OFF",renderer.getRenderOrderRebuilds());
                    System.out.printf("Particle Culling: %s | Shared Rendering: %s | " +"Rendered: %d | Culled: %d | Active: %d%n", particleManager.isParticleCullingEnabled() ? "ON" : "OFF",particleManager.isSharedRenderingEnabled() ? "ON" : "OFF",particleManager.getRenderedParticles(),particleManager.getCulledParticles(),particleManager.getParticleCount());
                    System.out.printf("Particle Pool: %s | Available: %d | " +"Created: %d | Reused: %d%n",particleManager.isPoolingEnabled() ? "ON" : "OFF",particleManager.getPooledParticleCount(),particleManager.getParticlesCreated(),particleManager.getParticlesReused());
                    System.out.printf("Average Update: %.3f ms | Average Render: %.3f ms | " +"Average Particle Render: %.3f ms%n",profiler.getAverageTimeMillis("fixedUpdate"),profiler.getAverageTimeMillis("render"),profiler.getAverageTimeMillis("renderParticles"));
                }
            }
        }
    } 

    public void resetPerformanceStats(){
        profiler.resetStatistics();
        resetDroppedUpdateStats();
        renderer.resetRenderOrderRebuilds();
        particleManager.resetPoolStats();
    }

    public void start() {
        camera.resetInterpolation();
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
        renderer.invalidateRenderOrder();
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
    public int getMaxFixedUpdatesPerFrame(){return maxFixedUpdatesPerFrame;}
    public void setMaxFixedUpdatesPerFrame(int max){
        if(max < 1) throw new IllegalArgumentException("invalid max");
        maxFixedUpdatesPerFrame = max;
    }
    public int getFixedUpdatesThisFrame(){return fixedUpdatesThisFrame;}
    public long getDroppedFixedUpdates(){return droppedFixedUpdates;}
    public double getDroppedSimulationTime(){return droppedSimulationTime;}
    public void resetDroppedUpdateStats(){
        droppedFixedUpdates = 0;
        droppedSimulationTime = 0;
    }
    public double getInterpolationAlpha(){return interpolationAlpha;}
    public boolean isInterpolationEnabled(){return interpolationEnabled;}
    public void setInterpolationEnabled(boolean enabled){interpolationEnabled = enabled;}
    public void setViewportCullingEnabled(boolean enabled){renderer.setViewportCullingEnabled(enabled);}
    public boolean isViewportCullingEnabled(){return renderer.isViewportCullingEnabled();}
    public int getRenderedObjects(){return renderer.getRenderedObjects();}
    public int getCulledObjects(){return renderer.getCulledObjects();}
    public boolean isRenderOrderCachingEnabled(){return renderer.isRenderOrderCachingEnabled();}
    public void setRenderOrderCachingEnabled(boolean enabled){renderer.setRenderOrderCachingEnabled(enabled);}
    public long getRenderOrderRebuilds(){return renderer.getRenderOrderRebuilds();}
    public void resetRenderOrderRebuilds(){renderer.resetRenderOrderRebuilds();}
}
