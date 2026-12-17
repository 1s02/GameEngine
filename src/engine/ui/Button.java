package engine.ui;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import engine.input.InputManager;

import java.awt.FontMetrics;

public class Button extends UIElement {
    private String text;
    private Font font = new Font("Arial", Font.PLAIN, 16);
    private Color textColor = Color.WHITE;
    private Color hoverColor = Color.GRAY;
    private Color pressedColor = Color.DARK_GRAY;
    private boolean hovered = false;
    private boolean pressed = false;
    private InputManager im;
    private Runnable onClick = null;
    private boolean enabled = true;
    private Color disabledColor = Color.LIGHT_GRAY;

    

    

    public Button(double x, double y, double width, double height, String text, InputManager im){
        super(x,y,width,height);
        this.text = text;
        this.im = im;
        setColor(Color.BLUE);
    }

    public void setOnClick(Runnable onClick){this.onClick = onClick;}

    @Override 
    public void update(){
        if(!enabled){hovered = false; pressed = false; return;}
        hovered = containsPoint(im.getMouseX(), im.getMouseY());
        pressed = hovered && im.isMouseButtonPressed(1);
        if(hovered && im.isMouseButtonJustPressed(1) && onClick != null) onClick.run();
    }

    @Override
    public void render(Graphics g){
        if(!enabled) g.setColor(disabledColor);
        else if(pressed) g.setColor(pressedColor);
        else if(hovered) g.setColor(hoverColor);
        else g.setColor(getColor());
        g.fillRect((int)getX(),(int)getY(), (int)getWidth(), (int)getHeight());

        g.setColor(textColor);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int center_x = (int)(getX() + (getWidth() - fm.stringWidth(text)) / 2);
        int center_y = (int)(getY() + (getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
        g.drawString(text, center_x , center_y);
    }

    public String getText() { return text;}
    public void setText(String text) {this.text = text;}
    public Font getFont() {return font;}
    public void setFont(Font font) {this.font = font;}
    public Color getTextColor() {return textColor;}
    public void setTextColor(Color textColor) {this.textColor = textColor;}
    public Color getHoverColor() {return hoverColor;}
    public void setHoverColor(Color hoverColor) {this.hoverColor = hoverColor;}
    public Color getPressedColor() {return pressedColor;}
    public void setPressedColor(Color pressedColor) {this.pressedColor = pressedColor;}
    public boolean isHovered() {return hovered;}
    public boolean isPressed() {return pressed;}
    public boolean isEnabled() {return enabled;}
    public void setEnabled(boolean enabled) {this.enabled = enabled;}
    public Color getDisabledColor() {return disabledColor;}
    public void setDisabledColor(Color disabledColor) {this.disabledColor = disabledColor;}

    

}
