package engine.animation;
import java.awt.image.BufferedImage;

public class Animation {
    private BufferedImage[] frames;
    private int currentFrame = 0;
    private int frameDelay;
    private int frameCounter = 0;
    private boolean playing = true;
    private boolean looping = true;

    public Animation(BufferedImage[] frames, int frameDelay) {
        if (frames == null || frames.length == 0) {
            throw new IllegalArgumentException("Frames cannot be null or empty");
        }
        if (frameDelay <= 0) {
            throw new IllegalArgumentException("Frame delay must be positive");
        }
        this.frames = frames;
        this.frameDelay = frameDelay;
    }

    public void update(){
        if(playing){
            frameCounter ++; 
            if(frameCounter >= frameDelay){
                currentFrame ++;
                if (currentFrame >= frames.length) {
                    if (looping) {
                        currentFrame = 0;
                    } else {
                        currentFrame = frames.length - 1;
                        playing = false;
                    }
                }
                frameCounter = 0;
            }
        }
    }

    public boolean isFinished(){
        return !looping && currentFrame == frames.length - 1 && playing == false;
    }

    public BufferedImage getCurrentFrame(){
        return frames[currentFrame];
    }

    public void play(){playing = true;}
    public void pause(){playing = false;}
    public void reset(){currentFrame = 0; frameCounter = 0;}

    public boolean getLooping(){return looping;}
    public void setLooping(boolean looping){this.looping = looping;}

}
