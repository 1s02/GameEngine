package engine.ui;
import java.awt.Font;
import java.awt.Graphics;

public class Label extends UIElement{
    private String text;
    private Font font = new Font("Arial", Font.PLAIN, 16);
    public Label(double x, double y, double width, double height, String text){
        super(x,y,width,height);
        this.text = text;
    }

    @Override 
    public void render(Graphics g){
        g.setFont(font);
        g.setColor(getColor());
        g.drawString(text, (int)getX(), (int)getY());
    }

    public String getText(){return text;}
    public void setText(String text){this.text = text;}

    public Font getFont(){return font;}
    public void setFont(Font font){this.font = font;}
}
