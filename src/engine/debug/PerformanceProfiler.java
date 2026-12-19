package engine.debug;
import java.util.HashMap;

public class PerformanceProfiler {
    private boolean enabled = true;
    private static final class Measurement{
        long startTime;
        long elapsedTime;
        long totalTime;
        long maxTime;
        long samples;
        boolean running;
    }
    private final HashMap<String, Measurement> measurements = new HashMap<>();

    public void start(String name){
        if(!enabled) return;
        if(name == null || name.isBlank())throw new IllegalStateException("Invalid name");
        Measurement measurement = measurements.computeIfAbsent(name, key -> new Measurement());
        if(measurement.running) throw new IllegalStateException("Measurement already running: " + name);
        measurement.running = true;
        measurement.startTime = System.nanoTime();
    }
    public void end(String name){
        if(!enabled) return;
        long now = System.nanoTime();
        Measurement measurement = measurements.get(name);
        if(measurement == null || !measurement.running) throw new IllegalStateException("Measurement not running: " + name);
        long elapsed = now - measurement.startTime;
        measurement.elapsedTime = elapsed;
        measurement.totalTime += elapsed;
        measurement.maxTime = Math.max(measurement.maxTime, elapsed);
        measurement.samples++;
        measurement.running = false;
    }
    
    public long getTimeNanos(String name){
        Measurement measurement = measurements.get(name);
        return measurement == null ? 0L : measurement.elapsedTime;
    }

    public double getTimeMillis(String name){
        return getTimeNanos(name)/1_000_000.0;
    }

    public void clear(){
        measurements.clear();
    }

    public boolean isEnabled(){return enabled;}

    public void setEnabled(boolean enabled){
        this.enabled = enabled;
        if(!enabled) clear();
    }

    public double getAverageTimeMillis(String name){
        Measurement measurement = measurements.get(name);
        if(measurement == null || measurement.samples == 0) return 0;

        return (double)measurement.totalTime / measurement.samples / 1_000_000.0;
    }
    public double getMaxTimeMillis(String name){
        Measurement measurement = measurements.get(name);
        return measurement == null ? 0 : measurement.maxTime / 1_000_000.0;
    }
    public long getSampleCount(String name){
        Measurement measurement = measurements.get(name);
        return measurement == null ? 0L : measurement.samples;
    }
    public boolean isRunning(String name){
        Measurement measurement = measurements.get(name);
        return measurement != null && measurement.running;
    }

    public void cancel(String name){
        Measurement measurement = measurements.get(name);
        if(measurement != null) measurement.running = false;
    }

    public void resetStatistics(){
        for(Measurement measurement : measurements.values()){
            measurement.elapsedTime = 0;
            measurement.totalTime = 0;
            measurement.maxTime = 0;
            measurement.samples = 0;
        }
    }
    

}