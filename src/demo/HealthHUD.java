package demo;
import java.awt.Color;

import engine.ui.ProgressBar;

public class HealthHUD extends ProgressBar{
    private TestObject player;
    public HealthHUD(TestObject player){
        super(10, 50, 200, 20);
        this.player = player;
        setColor(Color.GREEN);
        setMaxValue(player.getMaxHealth());
    }

    @Override 
    public void update(){
        setValue(player.getHealth());
    }
}