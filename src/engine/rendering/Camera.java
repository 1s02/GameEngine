package engine.rendering;
import engine.core.GameObject;
import engine.math.Vector2;

public class Camera {
    private Vector2 position = new Vector2(0,0);
    private double zoom = 1;
    private GameObject target = null;
    private double smoothness = 0.1;

    public void move(double x, double y){
        position = position.add(new Vector2(x,y));
    }

    public Vector2 worldToScreen(Vector2 worldPosition){
        return worldPosition.subtract(position).multiply(zoom);
    }

    public Vector2 screenToWorld(Vector2 screenPosition){
        return screenPosition.divide(zoom).add(position);
    }

    public void follow(GameObject target, double viewportWidth,double viewportHeight){
        double centerX = target.getX() + target.getWidth()/2;
        double centerY = target.getY() + target.getHeight()/2;
        double cameraX = centerX - viewportWidth / (2 * zoom);
        double cameraY = centerY - viewportHeight / (2 * zoom);
        Vector2 desiredPosition = new Vector2(cameraX, cameraY);
        Vector2 difference = desiredPosition.subtract(position);
        position = position.add(difference.multiply(smoothness));
    }

    public void clampToWorld(double worldWidth, double worldHeight, double viewportWidth, double viewportHeight) {
        double maxX = Math.max(0, worldWidth - viewportWidth / zoom);
        double maxY = Math.max(0, worldHeight - viewportHeight / zoom);
        double x = Math.max(0, Math.min(getX(), maxX));
        double y = Math.max(0, Math.min(getY(), maxY));
        position = new Vector2(x, y);
    }

    public double getZoom(){return zoom;}
    public void setZoom(double zoom){
        if(zoom > 0){this.zoom = zoom;}
    }

    public Vector2 getPosition(){return position;}
    public void setPosition(Vector2 position){this.position = position;}

    public double getX(){return position.getX();}
    public double getY(){return position.getY();}
    public void setX(double x){position.setX(x);}
    public void setY(double y){position.setY(y);}

    public GameObject getTarget(){return target;}
    public void setTarget(GameObject target){this.target = target;}

    public double getSmoothness(){return smoothness;}
    public void setSmoothness(double smoothness){
        if(smoothness>0 && smoothness <=1) this.smoothness = smoothness;
    }


}
