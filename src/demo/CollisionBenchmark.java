
package demo;

import engine.core.GameObject;
import engine.collision.CircleCollider;
import engine.physics.PhysicsEngine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class CollisionBenchmark {

    private static final int WARMUP_ITERATIONS = 15;
    private static final int TEST_ITERATIONS = 30;

    private static final long RANDOM_SEED = 12345L;

    private static final int[] OBJECT_COUNTS = {
        100, 500, 1000, 2000, 5000
    };

    private static final double[] CELL_SIZES = {
        8, 16, 32, 64
    };

    private static class BenchmarkBody extends GameObject {

        public BenchmarkBody(double x, double y,
                             double width, double height) {

            super(x, y, width, height);

            setGravityEnabled(false);
            setWorldBoundsEnabled(false);
            setIsTrigger(true);
        }

        @Override
        public void update() {
        }
    }

    private static class BenchmarkResult {

        double average;
        double median;
        double minimum;
        double maximum;

        long potentialPairs;
        long checks;
        long detected;
        long candidates;
        long occupiedCells;
    }

    public static void main(String[] args) {

        System.out.println("===== GAME ENGINE V2 BENCHMARK =====");
        System.out.println("Warmup iterations: " + WARMUP_ITERATIONS);
        System.out.println("Measured iterations: " + TEST_ITERATIONS);

        runSuite(false);
        runSuite(true);

        System.out.println("\n===== BENCHMARK COMPLETE =====");
    }

    private static ArrayList<GameObject> createObjects(
        int count, boolean crowded
    ) {

        ArrayList<GameObject> objects = new ArrayList<>();

        Random random = new Random(RANDOM_SEED);

        double worldSize = crowded
            ? 150.0
            : Math.sqrt(count) * 40.0;

        for (int i = 0; i < count; i++) {

            double x = random.nextDouble() * worldSize;
            double y = random.nextDouble() * worldSize;

            double size = 8 + random.nextDouble() * 8;

            BenchmarkBody body = new BenchmarkBody(
                x, y, size, size
            );

            if (i % 2 == 0) {
                body.setCollider(
                    new CircleCollider(body, size / 2.0)
                );
            }

            objects.add(body);
        }

        return objects;
    }

    private static BenchmarkResult benchmark(
        ArrayList<GameObject> objects,
        boolean spatial,
        double cellSize
    ) {

        PhysicsEngine physics = new PhysicsEngine();

        physics.setSpatialHashEnabled(spatial);
        physics.setSpatialCellSize(cellSize);

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            physics.handleCollisions(objects);
        }

        double[] times = new double[TEST_ITERATIONS];

        double total = 0;

        for (int i = 0; i < TEST_ITERATIONS; i++) {

            long start = System.nanoTime();

            physics.handleCollisions(objects);

            long end = System.nanoTime();

            times[i] = (end - start) / 1_000_000.0;

            total += times[i];
        }

        Arrays.sort(times);

        BenchmarkResult result = new BenchmarkResult();

        result.average = total / TEST_ITERATIONS;

        if (TEST_ITERATIONS % 2 == 0) {

            int middle = TEST_ITERATIONS / 2;

            result.median =
                (times[middle - 1] + times[middle]) / 2.0;

        } else {

            result.median = times[TEST_ITERATIONS / 2];
        }

        result.minimum = times[0];
        result.maximum = times[TEST_ITERATIONS - 1];

        result.potentialPairs = physics.getPotentialPairs();
        result.checks = physics.getCollisionChecks();
        result.detected = physics.getCollisionsDetected();
        result.candidates = physics.getBroadPhaseCandidates();
        result.occupiedCells = physics.getOccupiedCells();

        return result;
    }

    private static void runSuite(boolean crowded) {

        System.out.println(
            "\n===== " +
            (crowded ? "CROWDED WORLD" : "DISTRIBUTED WORLD") +
            " ====="
        );

        for (int count : OBJECT_COUNTS) {

            // Avoid an excessively expensive crowded benchmark.
            if (crowded && count > 2000) {
                continue;
            }

            System.out.println("\nObjects: " + count);

            ArrayList<GameObject> objects =
                createObjects(count, crowded);

            BenchmarkResult brute = benchmark(
                objects, false, 64
            );

            printResult("Brute force", brute, brute);

            for (double cellSize : CELL_SIZES) {

                BenchmarkResult spatial = benchmark(
                    objects, true, cellSize
                );

                printResult(
                    "Spatial " + (int) cellSize,
                    spatial,
                    brute
                );

                if (spatial.detected != brute.detected) {

                    System.out.println(
                        "[FAIL] Collision count mismatch!"
                    );

                    System.out.println(
                        "Expected: " + brute.detected +
                        " | Actual: " + spatial.detected
                    );

                    throw new AssertionError(
                        "Broad-phase collision mismatch"
                    );

                } else {

                    System.out.println(
                        "[PASS] Collision count matches brute force"
                    );
                }
            }
        }
    }

    private static void printResult(
        String name,
        BenchmarkResult result,
        BenchmarkResult brute
    ) {

        double speedup = brute.average / result.average;

        double reduction = brute.checks == 0
            ? 0
            : 100.0 * (1.0 -
                (double) result.checks / brute.checks);

        System.out.printf(
            "%-12s | Avg: %8.3f ms | Median: %8.3f ms " +
            "| Min: %8.3f ms | Max: %8.3f ms%n",
            name,
            result.average,
            result.median,
            result.minimum,
            result.maximum
        );

        System.out.printf(
            "Pairs: %d | Checks: %d | Detected: %d " +
            "| Candidates: %d | Cells: %d%n",
            result.potentialPairs,
            result.checks,
            result.detected,
            result.candidates,
            result.occupiedCells
        );

        System.out.printf(
            "Speedup: %.2fx | Checks eliminated: %.2f%%%n",
            speedup,
            reduction
        );
    }
}
