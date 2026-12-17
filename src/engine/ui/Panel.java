package engine.ui;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class Panel extends UIElement {
    private boolean borderEnabled = true;
    private Color borderColor = Color.WHITE;
    private float borderThickness = 1.0f;

    public Panel(double x, double y, double width, double height){
        super(x,y,width,height);
        setColor(Color.DARK_GRAY);
    }

    @Override
    public void render(Graphics g){
        g.setColor(getColor());
        g.fillRect((int)getX(), (int)getY(), (int)getWidth(), (int)getHeight());
        if (borderEnabled) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.drawRect((int)getX(), (int)getY(),(int)getWidth(), (int)getHeight());
        }
    }

    public boolean isBorderEnabled() {return borderEnabled;}
    public void setBorderEnabled(boolean borderEnabled) {this.borderEnabled = borderEnabled;}
    public Color getBorderColor() {return borderColor;}
    public void setBorderColor(Color borderColor) {this.borderColor = borderColor;}
    public float getBorderThickness() {return borderThickness;}
    public void setBorderThickness(float borderThickness) {if(borderThickness > 0) this.borderThickness = borderThickness;}
    

   
    
}
