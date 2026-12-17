package demo;
import engine.core.Engine;
import engine.scene.Scene;
import engine.ui.Button;
import engine.ui.Panel;

public class MenuScene extends Scene {

    public MenuScene(Engine engine){
        super(engine, "menu");
    }

    @Override
    public void onEnter(){
        engine.getCamera().setTarget(null);
        engine.getCamera().setZoom(1);
        engine.setDebugColliders(false);

        Panel panel = new Panel(100, 50, 300, 350);
        panel.setLayer(99);
        panel.setOpacity(0.8f);

        Button button = new Button(150, 225, 200, 50,"Play", engine.getInputManager());
        button.setEnabled(true);
        button.setLayer(100);

        button.setOnClick(() -> {
            engine.getSceneManager().switchScene("level1");
        });

        engine.addObject(panel);
        engine.addObject(button);
    }
}