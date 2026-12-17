package engine.core;
import java.awt.Color;
import java.awt.Graphics;

public class StaticObject extends GameObject {
    public StaticObject(double x, double y, double width, double height){
        super(x,y,width,height);
        isStatic = true;
        this.color = Color.BLUE;
    }

    @Override
    public void update() {
    }

    public void render(Graphics g) {
        super.render(g);
    }
    
}
