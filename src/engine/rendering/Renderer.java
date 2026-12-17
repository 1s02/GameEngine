package engine.rendering;

import javax.swing.*;

import engine.collision.BoxCollider;
import engine.collision.CircleCollider;
import engine.core.GameObject;
import engine.particles.ParticleManager;
import engine.tilemap.TileMap;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

public class Renderer extends JPanel {

    private ArrayList<GameObject> gameObjects;
    private Camera camera;
    private ParticleManager particleManager;
    private boolean debugColliders = false;
    private int frameCounter = 0;
    private int fps = 0;
    private TileMap tileMap;

    public Renderer(int width, int height, ArrayList<GameObject> gameObjects, Camera camera, ParticleManager particleManager){
        this.gameObjects = gameObjects;
        this.camera = camera;
        this.particleManager = particleManager;
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        renderTileMap(g);
        ArrayList<GameObject> sortedObjects = new ArrayList<>(gameObjects);

        sortedObjects.sort(Comparator.comparingInt(GameObject::getLayer));

        for(GameObject object : sortedObjects){
            if(!object.getScreenSpace()){
                renderObject(g, object);
            }
        }
        renderParticles(g);

        for(GameObject object : sortedObjects){
            if(object.getScreenSpace()){
                renderObject(g, object);
            }
        }
        if(debugColliders){
            renderDebugColliders(g, sortedObjects);
        }
        frameCounter++;
    }

    private void renderObject(Graphics g, GameObject object){
        if(!object.getVisible() || !object.getActive()) return;

        Graphics2D copy = (Graphics2D) g.create();

        try {
            double centerX = object.getX() + object.getWidth()/2;
            double centerY = object.getY() + object.getHeight()/2;
            double angleRads = Math.toRadians(object.getRotation());

            double sx = object.getScaleX();
            double sy = object.getScaleY();

            copy.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, object.getOpacity()
            ));

            if(!object.getScreenSpace()){
                applyCamera(copy);
            }

            if(object.getFlipX()) sx = -sx;
            if(object.getFlipY()) sy = -sy;

            copy.translate(centerX, centerY);
            copy.rotate(angleRads);
            copy.scale(sx, sy);
            copy.translate(-centerX, -centerY);

            object.render(copy);

        } finally {
            copy.dispose();
        }
    }

    private void renderParticles(Graphics g){
        Graphics2D copy = (Graphics2D) g.create();
        try {
            applyCamera(copy);
            particleManager.render(copy);
        } finally {
            copy.dispose();
        }
    }

    private void applyCamera(Graphics2D g){
        g.scale(camera.getZoom(), camera.getZoom());
        g.translate(-camera.getX(), -camera.getY());
    }

    private void renderDebugColliders(Graphics g, ArrayList<GameObject> sortedObjects){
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
}
