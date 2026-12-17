package engine.ui;
import engine.core.GameObject;

public abstract class UIElement extends GameObject{
    public UIElement(double x, double y, double width, double height){
        super(x,y,width,height);
        setStatic(true);
        setScreenSpace(true);
        setCollisionEnabled(false);
        setLayer(100);
    }

    public boolean containsPoint(double x, double y){
        return x >= getX() && x <= getX() + getWidth() && y >= getY() && y <= getY() + height;
    }
    
    @Override
    public void update(){
    }


}