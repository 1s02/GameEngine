package engine.rendering;

import javax.swing.*;
import engine.debug.PerformanceProfiler;
import engine.collision.BoxCollider;
import engine.collision.CircleCollider;
import engine.core.GameObject;
import engine.particles.ParticleManager;
import engine.tilemap.TileMap;
import engine.math.Vector2;
import engine.math.MathUtils;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import engine.collision.AABB;

public class Renderer extends JPanel {

    private ArrayList<GameObject> gameObjects;
    private Camera camera;
    private ParticleManager particleManager;
    private boolean debugColliders = false;
    private int frameCounter = 0;
    private int fps = 0;
    private TileMap tileMap;
    private double interpolationAlpha = 1;
    private boolean viewportCullingEnabled = true;
    private int renderedObjects = 0;
    private int culledObjects = 0;
    private PerformanceProfiler profiler;
    private final ArrayList<GameObject> sortedObjects = new ArrayList<>();
    private boolean renderOrderDirty = true;
    private boolean renderOrderCachingEnabled = true;
    private long renderOrderRebuilds = 0;
    private long lastRenderOrderVersion = -1;


    public Renderer(int width, int height, ArrayList<GameObject> gameObjects, Camera camera, ParticleManager particleManager){
        this.gameObjects = gameObjects;
        this.camera = camera;
        this.particleManager = particleManager;
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g){
        startProfile("render");
        try {
            super.paintComponent(g);
            renderedObjects = 0;
            culledObjects = 0;
            AABB viewport = camera.getViewportBounds(getWidth(), getHeight());
            startProfile("renderTiles");
            renderTileMap(g);
            endProfile("renderTiles");

            startProfile("renderSort");
            long currentVersion = GameObject.getRenderOrderVersion();
            if(currentVersion != lastRenderOrderVersion){
                invalidateRenderOrder();
                lastRenderOrderVersion = currentVersion;
            }
            if(renderOrderDirty || !renderOrderCachingEnabled){
                rebuildRenderOrder();
            }
            endProfile("renderSort");
            startProfile("renderWorld");
            for(GameObject object : sortedObjects){
                if(object.getScreenSpace()) continue;
                if(!object.getActive() || !object.getVisible()) continue;
                if(viewportCullingEnabled && object.isViewportCullingEnabled() && !viewport.overlaps(object.getRenderBounds(interpolationAlpha))){
                    culledObjects++;
                    continue;
                }
                renderObject(g, object);
                renderedObjects++;
            }
            endProfile("renderWorld");

            startProfile("renderParticles");
            renderParticles(g,viewport);
            endProfile("renderParticles");

            startProfile("renderUI");

            for(GameObject object : sortedObjects){
                if(object.getScreenSpace()){
                    renderObject(g, object);
                }
            }
            endProfile("renderUI");

            startProfile("renderDebug");
            if(debugColliders){
                renderDebugColliders(g, sortedObjects);
            }
            endProfile("renderDebug");
            frameCounter++;

        } finally {
            if(profiler != null){
                profiler.cancel("renderTiles");
                profiler.cancel("renderSort");
                profiler.cancel("renderWorld");
                profiler.cancel("renderParticles");
                profiler.cancel("renderUI");
                profiler.cancel("renderDebug");
                if(profiler.isRunning("render")){
                    profiler.end("render");
                }
            }
        }
    }

    private void renderObject(Graphics g, GameObject object){
        if(!object.getVisible() || !object.getActive()) return;
        Graphics2D copy = (Graphics2D)g.create();
        try{
            copy.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,object.getOpacity()));
            if(!object.getScreenSpace()){
                applyCamera(copy);
                if(interpolationAlpha < 1 && !object.isStatic()){
                    Vector2 interpolated = object.getInterpolatedPosition(interpolationAlpha);
                copy.translate(interpolated.getX() - object.getX(),interpolated.getY() - object.getY());
                }
            }
            double sx = object.getScaleX();
            double sy = object.getScaleY();
            if(object.getFlipX()) sx = -sx;
            if(object.getFlipY()) sy = -sy;
            double rotation = object.getRotation();
            if(rotation != 0 || sx != 1 || sy != 1){
                double centerX = object.getX() + object.getWidth() / 2.0;
                double centerY = object.getY() + object.getHeight() / 2.0;
                copy.translate(centerX, centerY);
                if(rotation != 0){
                    copy.rotate(Math.toRadians(rotation));
                }
                if(sx != 1 || sy != 1){
                    copy.scale(sx, sy);
                }
                copy.translate(-centerX, -centerY);
            }

            object.render(copy);
        }finally{
            copy.dispose();
        }
    }

    private void renderParticles(Graphics g, AABB viewport){
        Graphics2D copy = (Graphics2D)g.create();
        try{
            applyCamera(copy);
            particleManager.render(copy,interpolationAlpha,viewport);
        }finally{
            copy.dispose();
        }
    }

    private void applyCamera(Graphics2D g){
        g.scale(camera.getZoom(), camera.getZoom());
        g.translate(-camera.getRenderX(), -camera.getRenderY());
    }

    private void renderDebugColliders(Graphics g, ArrayList<GameObject> sortedObjects){
        if(!debugColliders) return;
        Graphics2D copy = (Graphics2D) g.create();
        try {
            applyCamera(copy);
            for(GameObject object : sortedObjects){
                if(object.getActive() && !object.getScreenSpace()){
                    renderCollider(copy, object);
                }
            }
        } finally {
            copy.dispose();
        }
    }

    private void renderCollider(Graphics2D g, GameObject object){
        if(!object.getCollisionEnabled()) return;
        g.setColor(Color.GREEN);

        if(object.getCollider() instanceof BoxCollider){
            BoxCollider collider = (BoxCollider) object.getCollider();
            g.drawRect((int) collider.getLeft(),(int) collider.getTop(),(int) collider.getWidth(),(int) collider.getHeight());
        }
        else if(object.getCollider() instanceof CircleCollider){
            CircleCollider collider = (CircleCollider) object.getCollider();
            g.drawOval( (int) collider.getLeft(),(int) collider.getTop(),(int) (collider.getRadius() * 2),(int) (collider.getRadius() * 2));
        }
    }
    public void calculateFPS(double elapsedTime){
        if(elapsedTime <= 0) return;
        fps = (int) Math.round(frameCounter / elapsedTime);
        frameCounter = 0;
    }

    public int getFPS(){return fps;}

    public boolean getDebugColliders(){return debugColliders;}

    public void setDebugColliders(boolean debugColliders){
        this.debugColliders = debugColliders;
    }

    public void setTileMap(TileMap tileMap){
        this.tileMap = tileMap;
    }

    private void renderTileMap(Graphics g){
        if(tileMap == null) return;
        Graphics2D copy = (Graphics2D) g.create();
        try {
            applyCamera(copy);
            tileMap.render(copy,camera,getWidth(),getHeight());
        } finally {
            copy.dispose();
        }
    }

    public void setInterpolationAlpha(double alpha){
        if(!Double.isFinite(alpha)) throw new IllegalArgumentException("Invalid alpha");
        interpolationAlpha = MathUtils.clamp(alpha, 0, 1); 
    }

    public boolean isViewportCullingEnabled(){return viewportCullingEnabled;}
    public void setViewportCullingEnabled(boolean enabled){viewportCullingEnabled = enabled;}
    public int getRenderedObjects(){return renderedObjects;}
    public int getCulledObjects(){return culledObjects;}
    public void setProfiler(PerformanceProfiler profiler){this.profiler = profiler;}
    private void startProfile(String name){
        if(profiler != null) profiler.start(name);
    }

    private void endProfile(String name){
        if(profiler != null) profiler.end(name);
    }

    public void invalidateRenderOrder(){
        renderOrderDirty = true;
    }
    private void rebuildRenderOrder(){
        sortedObjects.clear();
        sortedObjects.addAll(gameObjects);
        sortedObjects.sort(Comparator.comparingInt(GameObject::getLayer));
        renderOrderDirty = false;
        renderOrderRebuilds++;
    }

    public boolean isRenderOrderCachingEnabled(){return renderOrderCachingEnabled;}
    public void setRenderOrderCachingEnabled(boolean enabled){renderOrderCachingEnabled = enabled; invalidateRenderOrder();}
    public long getRenderOrderRebuilds(){return renderOrderRebuilds;}
    public void resetRenderOrderRebuilds(){renderOrderRebuilds = 0;}
}
