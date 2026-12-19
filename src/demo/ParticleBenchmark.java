
package demo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import engine.collision.AABB;
import engine.math.Vector2;
import engine.particles.ParticleManager;

public class ParticleBenchmark {

    private static final int PARTICLE_COUNT = 5000;
    private static final int WARMUP = 100;
    private static final int SAMPLES = 300;

    public static void main(String[] args){
        System.out.println("===== PARTICLE BENCHMARK =====");

        benchmark("A: Baseline", false, false);
        benchmark("B: Shared rendering", true, false);
        benchmark("C: Culling only", false, true);
        benchmark("D: Fully optimized", true, true);

        benchmarkPooling(false);
        benchmarkPooling(true);
    }

    private static void benchmark(
        String name,
        boolean shared,
        boolean culling
    ){
        ParticleManager manager = new ParticleManager();

        manager.setSharedRenderingEnabled(shared);
        manager.setParticleCullingEnabled(culling);

        for(int i = 0; i < PARTICLE_COUNT; i++){
            double x = (i * 37) % 1500;
            double y = (i * 53) % 1500;

            manager.emitBurst(
                new Vector2(x, y),
                Color.ORANGE,
                1, 0, 5, 10
            );
        }

        BufferedImage image = new BufferedImage(
            500, 500,
            BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        AABB viewport = new AABB(0, 0, 500, 500);

        long total = 0;
        long maximum = 0;

        try{
            for(int i = 0; i < WARMUP; i++){
                manager.render(g, 1, viewport);
            }

            for(int i = 0; i < SAMPLES; i++){
                long start = System.nanoTime();

                manager.render(g, 1, viewport);

                long elapsed = System.nanoTime() - start;

                total += elapsed;
                maximum = Math.max(maximum, elapsed);
            }
        }finally{
            g.dispose();
        }

        System.out.println("\n" + name);

        System.out.printf(
            "Average: %.3f ms | Max: %.3f ms%n",
            (double)total / SAMPLES / 1_000_000.0,
            maximum / 1_000_000.0
        );

        System.out.printf(
            "Rendered: %d | Culled: %d%n",
            manager.getRenderedParticles(),
            manager.getCulledParticles()
        );
    }

    private static void benchmarkPooling(boolean enabled){
        ParticleManager manager = new ParticleManager();

        manager.setPoolingEnabled(enabled);

        Vector2 origin = new Vector2(100, 100);

        for(int i = 0; i < 50; i++){
            manager.emitBurst(
                origin, Color.WHITE,
                5000, 0, 5, 0.1
            );

            manager.update(0.2);
        }

        manager.resetPoolStats();

        long start = System.nanoTime();

        for(int i = 0; i < 200; i++){
            manager.emitBurst(
                origin, Color.WHITE,
                5000, 0, 5, 0.1
            );

            manager.update(0.2);
        }

        double elapsed =
            (System.nanoTime() - start) / 1_000_000.0;

        System.out.println(
            "\nPooling: " + (enabled ? "ON" : "OFF")
        );

        System.out.printf(
            "Total time: %.3f ms%n", elapsed
        );

        System.out.printf(
            "Created: %d | Reused: %d | Pool: %d%n",
            manager.getParticlesCreated(),
            manager.getParticlesReused(),
            manager.getPooledParticleCount()
        );
    }
}
