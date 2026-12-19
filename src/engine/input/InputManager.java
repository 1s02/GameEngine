package engine.input;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.HashMap;

import engine.math.Vector2;
import engine.rendering.Camera;

public class InputManager implements KeyListener, MouseListener, MouseMotionListener{
    private boolean[] keys = new boolean[256];
    private int mouseX = 0;
    private int mouseY = 0;
    private boolean[] mouseButtons = new boolean[4];
    private boolean[] keysJustPressed = new boolean[256];
    private boolean[] mouseButtonsJustPressed = new boolean[4];
    private boolean[] keysJustReleased = new boolean[256];
    private boolean[] mouseButtonsJustReleased = new boolean[4];
    private HashMap<String, Integer> keyBindings = new HashMap<>();

    public void bindKey(String action, int keyCode){
        keyBindings.put(action,keyCode);
    }

    public void removeBinding(String action){
        keyBindings.remove(action);
    }

    public boolean isActionPressed(String action) {
        if (!keyBindings.containsKey(action)) return false;
        return isKeyPressed(keyBindings.get(action));
    }

    public boolean isActionJustPressed(String action) {
        if (!keyBindings.containsKey(action)) return false;
        return isKeyJustPressed(keyBindings.get(action));
    }

    public boolean isActionJustReleased(String action) {
        if (!keyBindings.containsKey(action)) return false;
        return isKeyJustReleased(keyBindings.get(action));
    }

    public boolean consumeActionJustPressed(String action){
        if(isActionJustPressed(action)){
            int keyCode = keyBindings.get(action);
            keysJustPressed[keyCode] = false;
            return true;
        }
        return false;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key >= 0 && key < keys.length) {
            if(keys[key] == false)keysJustPressed[key] = true;
            keys[key] = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key >= 0 && key < keys.length) {
            if(keys[key] == true){keysJustReleased[key] = true;}
            keys[key] = false;
        }
    }
       
    @Override
    public void keyTyped(KeyEvent e) {}

    public boolean isKeyPressed(int keyCode){
        if (keyCode < 0 || keyCode >= keys.length) {
        return false;
        }
        return keys[keyCode];
    }

    public boolean isKeyJustPressed(int keyCode){
        if (keyCode < 0 || keyCode >= keys.length) {
          return false;
        }
        return keysJustPressed[keyCode];
    }

    public boolean isMouseButtonJustPressed(int keyCode){
        if (keyCode <= 0 || keyCode >= mouseButtons.length) {
          return false;
        }
        return mouseButtonsJustPressed[keyCode];
    }

    public void resetJustPressed(){
        for(int i = 0; i < keysJustPressed.length; i++) keysJustPressed[i] = false;
        for(int i = 0; i < mouseButtonsJustPressed.length; i++) mouseButtonsJustPressed[i] = false;
        for(int i = 0; i < keysJustReleased.length; i++) keysJustReleased[i] = false;
        for(int i = 0; i < mouseButtonsJustReleased.length; i++) mouseButtonsJustReleased[i] = false;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        if(e.getButton() > 0 && e.getButton() < mouseButtons.length){
            if(mouseButtons[e.getButton()] == false) mouseButtonsJustPressed[e.getButton()] = true;
            mouseButtons[e.getButton()] = true;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if(e.getButton() > 0 && e.getButton() < mouseButtons.length){
            if(mouseButtons[e.getButton()] == true){mouseButtonsJustReleased[e.getButton()] = true;}
            mouseButtons[e.getButton()] = false;
        }
    }

    public boolean isKeyJustReleased(int keyCode){
        if (keyCode <= 0 || keyCode >= keys.length) {
          return false;
        }
        return keysJustReleased[keyCode];
    }

    public boolean isMouseButtonJustReleased(int keyCode){
        if (keyCode <= 0 || keyCode >= mouseButtons.length) {
          return false;
        }
        return mouseButtonsJustReleased[keyCode];
    }

    public int getMouseX(){return mouseX;}

    public int getMouseY(){return mouseY;}

    public boolean isMouseButtonPressed(int button){
        if(button <= 0 || button >= mouseButtons.length) return false;
        return mouseButtons[button];
    }

    public Vector2 getMousePosition(){
        return new Vector2(getMouseX(), getMouseY());
    };

    public Vector2 getMouseWorldPosition(Camera camera){
        return camera.renderScreenToWorld(getMousePosition());
    }

}