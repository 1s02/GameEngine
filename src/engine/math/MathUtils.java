package engine.math;

public final class MathUtils {
    public static final double EPSILON = 1e-9;

    private MathUtils(){}

    public static double clamp(double value, double min, double max){
        if(min > max) throw new IllegalArgumentException("min cant be greater than max");
            return Math.max(min,Math.min(max,value));
        }

        public static double lerp(double start, double end, double t){
            return start + ((end - start) * t);
        }

        public static double inverseLerp(double start, double end, double value){
            if(start == end) return 0;
            return (value-start)/(end-start);
        }
        public static boolean approximatelyEqual(double a, double b){
            return Math.abs(a-b) <= EPSILON;
        }
        public static double normalizeAngle(double angle){
            if(!Double.isFinite(angle)) throw new IllegalArgumentException("Enter a finite angle");
            double result = angle % (2 * Math.PI);
            if(result < 0) result += 2 * Math.PI;
            return result >= 2 * Math.PI ? 0 : result;
        }
        public static double moveTowards(double current, double target, double maxDelta){
            if(!Double.isFinite(maxDelta) || maxDelta < 0) throw new IllegalArgumentException("Enter valid values");
            double remainingDistance = target - current;
            if(Math.abs(remainingDistance) <= maxDelta) return target;
            return current + Math.signum(remainingDistance) * maxDelta;
        }
        public static double smoothstep(double start, double end, double t){
            t = clamp(t,0,1);
            double s = (t*t)*(3-(2*t));
            return lerp(start,end,s);
        }
}