package demo;
import java.awt.event.KeyEvent;

import engine.audio.AudioManager;
import engine.core.Engine;
import engine.input.InputManager;
import engine.scene.SceneManager;

public class Main {
    public static void main(String[] args){
        Engine e = new Engine("Game Engine V1.0", 500, 500);

        AudioManager audio = e.getAudioManager();

        audio.loadSound("jump", "src/audios/jump.wav");
        audio.loadSound("coin", "src/audios/coin.wav");
        audio.loadSound("damage", "src/audios/damage.wav");
        audio.loadSound("music", "src/audios/music.wav");

        InputManager im = e.getInputManager();

        im.bindKey("moveLeft", KeyEvent.VK_A);
        im.bindKey("moveRight", KeyEvent.VK_D);
        im.bindKey("jump", KeyEvent.VK_W);
        im.bindKey("pause", KeyEvent.VK_ESCAPE);
        im.bindKey("back", KeyEvent.VK_M);

        e.setShowStats(true);
        e.setDebugColliders(false);

        SceneManager sm = e.getSceneManager();

        sm.addScene(new MenuScene(e));
        sm.addScene(new LevelScene(e));

        sm.switchScene("menu");

        e.start();
    }
}