package demo;
import engine.ui.Label;

public class ScoreHUD extends Label {
    private TestObject player;

    public ScoreHUD(TestObject player){
        super(10, 20, 100, 20,"Score: 0");
        this.player = player;
    }

    @Override
    public void update() {
        setText("Score: " + player.getScore());
    }
    
}
