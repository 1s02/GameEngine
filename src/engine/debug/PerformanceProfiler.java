package engine.debug;
import java.util.HashMap;

public class PerformanceProfiler {
    private final HashMap<String, Long> startTimes = new HashMap<>();
    private final HashMap<String, Long> elapsedTimes = new HashMap<>();
    private boolean enabled = true;

    public void start(String name){
        if(!enabled) return;
        if(name == null || name.isBlank() || startTimes.containsKey(name)) throw new IllegalStateException("Invalid name");
        startTimes.put(name,System.nanoTime());
    }
    public void end(String name){
        if(!enabled) return;
        if(name == null || name.isBlank() || !startTimes.containsKey(name)) throw new IllegalStateException("Invalid name");
        elapsedTimes.put(name,System.nanoTime() - startTimes.get(name));
        startTimes.remove(name);
    }
    public long getTimeNanos(String name){
        return elapsedTimes.getOrDefault(name,0L);
    }
    public double getTimeMillis(String name){
        return getTimeNanos(name)/1_000_000.0;
    }
    public void clear(){
        startTimes.clear();
        elapsedTimes.clear();
    }
    public boolean isEnabled(){return enabled;}

    public void setEnabled(boolean enabled){
        this.enabled = enabled;
        if(!enabled) clear();
    }
    

}