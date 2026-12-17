package engine.audio;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;

public class AudioManager {
    private HashMap<String, Clip> sounds = new HashMap<>();
    private double masterVolume = 1.0;
    private boolean muted = false;
    private HashMap<String, Double> soundVolumes = new HashMap<>();

    public AudioManager(){}

    public void loadSound(String name, String path){
        double defaultVolume = 1.0;
        if(sounds.containsKey(name)) return;
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path))) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            sounds.put(name, clip);
            soundVolumes.put(name, defaultVolume);
            applyVolume(name);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public Clip getSound(String name){
        return sounds.get(name);
    }

    public boolean hasSound(String name){
        return sounds.containsKey(name);
    }

    public void playSound(String name){
        if(hasSound(name)){
        sounds.get(name).stop();
        sounds.get(name).setFramePosition(0);
        sounds.get(name).start();
        }
    }

    public void stopSound(String name){
        if(hasSound(name)){
        sounds.get(name).stop();
        sounds.get(name).setFramePosition(0);
        }
    }

    public void pauseSound(String name){
        if(hasSound(name)) sounds.get(name).stop();
    }

    public void resumeSound(String name){
        if(hasSound(name)) sounds.get(name).start();
    }

    public boolean isPlaying(String name){
        if(!hasSound(name)) return false;
        return sounds.get(name).isRunning();
    }

    public void loopSound(String name){
        if(hasSound(name)){
            stopSound(name);
            getSound(name).loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void loopSound(String name, int count){
        if(hasSound(name) && count >= 0){
            stopSound(name);
            getSound(name).loop(count);
        }
    }

    public void setVolume(String name, double volume){
        if(!hasSound(name)) return;
        if(!(volume >= 0 && volume <= 1)) return;
        soundVolumes.put(name, volume);
        applyVolume(name);
    }

    public double getVolume(String name){
        if(!hasSound(name)) return -1;
        return soundVolumes.get(name);
    }

    private void applyVolume(String name){
        if(!hasSound(name)) return;
        Clip clip = getSound(name);
        double effectiveVolume = muted ? 0 : getVolume(name) * masterVolume;
        if(clip.isControlSupported(FloatControl.Type.MASTER_GAIN)){
            FloatControl control = (FloatControl)
            clip.getControl(FloatControl.Type.MASTER_GAIN);
            if(effectiveVolume == 0) control.setValue(control.getMinimum());
            else{
                float decibels = (float)(20 * Math.log10(effectiveVolume));
                control.setValue(Math.max(control.getMinimum(),Math.min(decibels, control.getMaximum())));
            }
        }
        if(clip.isControlSupported(BooleanControl.Type.MUTE)){
            BooleanControl control = (BooleanControl)
            clip.getControl(BooleanControl.Type.MUTE);
            control.setValue(effectiveVolume == 0);
        }
    }

    public void setMasterVolume(double volume){
        if(!(volume >= 0 && volume <= 1)) return;
        masterVolume = volume;
        for(String name : sounds.keySet()){
            applyVolume(name);
        }
    }
    public double getMasterVolume(){return masterVolume;}

    public void mute(){
        muted = true;
        for(String name : sounds.keySet()){
            applyVolume(name);
        }
    }

    public void unmute(){
        muted = false;
        for(String name : sounds.keySet()){
            applyVolume(name);
        }
    }

    public boolean isMuted(){
        return muted;
    }

    public void toggleMute(){
        if(isMuted())unmute();
        else mute();
    }

    public void unloadSound(String name){
        if(hasSound(name)){
            Clip clip = sounds.get(name);
            clip.stop();
            clip.close();
            sounds.remove(name);
            soundVolumes.remove(name);
        }
    }

    public void stopAllSounds(){
        for(String name: sounds.keySet()){
            stopSound(name);
        }
    }

    public void clearSounds(){
        for(Clip clip: sounds.values()){
            clip.stop();
            clip.close();
        }
        sounds.clear();
        soundVolumes.clear();
    }

    public int getSoundCount(){return sounds.size();}

}
