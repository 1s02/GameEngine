package engine.ui;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FontMetrics;

public class ProgressBar extends UIElement {
    private double value = 100;
    private double maxValue = 100;
    private Color backgroundColor = Color.DARK_GRAY;
    private boolean borderEnabled = true;
    private Color borderColor = Color.WHITE;
    private float borderThickness = 1.0f;
    private boolean showText = false;
    private Color textColor = Color.WHITE;
    private Font font = new Font("Arial", Font.PLAIN, 12);


    public ProgressBar(double x, double y, double width, double height){
        super(x,y,width,height);
    }

    public double getValue(){return value;}
    public void setValue(double value){this.value = Math.max(0, Math.min(value, maxValue));}

    public double getMaxValue(){return maxValue;}
    public void setMaxValue(double maxValue){
        if (maxValue > 0) {
        this.maxValue = maxValue;
        setValue(value);
    }}

    public Color getBackgroundColor(){return backgroundColor;}
    public void setBackgroundColor(Color backgroundColor){this.backgroundColor = backgroundColor;}

    @Override
    public void render(Graphics g){
        g.setColor(backgroundColor);
        g.fillRect((int)getX(), (int)getY(), (int)getWidth(), (int)getHeight());
        g.setColor(getColor());
        g.fillRect((int)getX(), (int)getY(), (int)(getWidth() * value/maxValue), (int)getHeight());
        if (borderEnabled) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.drawRect((int)getX(), (int)getY(),(int)getWidth(), (int)getHeight());
        }
        if(showText){
            String valueMaxValue = value + "/" + maxValue;
            g.setColor(textColor);
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();
            int center_x = (int)(getX() + (getWidth() - fm.stringWidth(valueMaxValue)) / 2);
            int center_y = (int)(getY() + (getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
            g.drawString(valueMaxValue, center_x , center_y);
        }
    }

    public boolean getBorderEnabled(){return borderEnabled;}
    public void setBorderEnabled(boolean borderEnabled){this.borderEnabled = borderEnabled;}

    public Color getBorderColor(){return borderColor;}
    public void setBorderColor(Color bordeColor){this.borderColor = bordeColor;}

    public float getBorderThickness(){return borderThickness;}
    public void setBorderThickness(float borderThickness){if(borderThickness > 0)this.borderThickness = borderThickness;}

    public boolean isShowText() {return showText;}
    public void setShowText(boolean showText) {this.showText = showText;}

    public Color getTextColor() {return textColor;}
    public void setTextColor(Color textColor) {this.textColor = textColor;}

    public Font getFont() {return font;}
    public void setFont(Font font) {this.font = font;}
    
}
