
package demo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Paint;
import java.awt.Composite;
import java.awt.image.BufferedImage;
import java.util.HashSet;

import engine.math.Vector2;
import engine.collision.AABB;
import engine.core.GameObject;
import engine.core.StaticObject;
import engine.spatial.SpatialHash;
import engine.particles.Particle;
import engine.particles.ParticleManager;
import engine.debug.PerformanceProfiler;

public class PerformanceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean result){
        if(result){
            passed++;
            System.out.println("[PASS] " + name);
        }else{
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean near(double a, double b){
        return Math.abs(a - b) <= 1e-9;
    }

    public static void main(String[] args){
        testParticles();
        testPooling();
        testParticleRendering();
        testSpatialHash();
        testRenderBounds();
        testProfiler();

        System.out.println("\n===== FINAL RESULTS =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if(failed > 0){
            throw new AssertionError(
                "Performance regression tests failed"
            );
        }

        System.out.println("ALL TESTS PASSED");
    }

    private static void testParticles(){
        System.out.println("\n===== PARTICLES =====");

        Particle particle = new Particle(
            new Vector2(10, 20),
            new Vector2(100, 0),
            Color.RED,
            5,
            2
        );

        check("Initial interpolation",
            near(particle.getInterpolatedPosition(0).getX(), 10));

        particle.update(0.1);

        check("Particle movement",
            near(particle.getPosition().getX(), 20));

        check("Previous position",
            near(particle.getInterpolatedPosition(0).getX(), 10));

        check("Interpolated position",
            near(particle.getInterpolatedPosition(0.5).getX(), 15));

        check("Current position",
            near(particle.getInterpolatedPosition(1).getX(), 20));

        check("Lifetime update",
            near(particle.getLifetime(), 1.9));
    }

    private static void testPooling(){
        System.out.println("\n===== PARTICLE POOL =====");

        ParticleManager manager = new ParticleManager();

        manager.emitBurst(
            new Vector2(0, 0),
            Color.RED, 100, 0, 5, 0.1
        );

        check("Particles created",
            manager.getParticlesCreated() == 100);

        check("Active particles",
            manager.getParticleCount() == 100);

        manager.update(0.2);

        check("Expired particles removed",
            manager.getParticleCount() == 0);

        check("Expired particles pooled",
            manager.getPooledParticleCount() == 100);

        manager.emitBurst(
            new Vector2(100, 100),
            Color.BLUE, 100, 0, 10, 2
        );

        check("Particles reused",
            manager.getParticlesReused() == 100);

        check("No additional particle creation",
            manager.getParticlesCreated() == 100);

        check("Pool emptied by reuse",
            manager.getPooledParticleCount() == 0);

        manager.update(0.5);

        check("Reused lifetime reset",
            manager.getParticleCount() == 100);

        manager.clear();

        check("Clear active particles",
            manager.getParticleCount() == 0);

        check("Clear returns managed particles",
            manager.getPooledParticleCount() == 100);

        manager.setMaxPoolSize(20);

        check("Pool capacity enforced",
            manager.getPooledParticleCount() == 20);

        manager.setPoolingEnabled(false);

        check("Disabling clears pool",
            manager.getPooledParticleCount() == 0);

        manager.emitBurst(
            new Vector2(0, 0),
            Color.RED, 10, 0, 5, 0.1
        );

        manager.update(0.2);

        check("Disabled pool stays empty",
            manager.getPooledParticleCount() == 0);

        manager.setPoolingEnabled(true);

        manager.addParticle(new Particle(
            new Vector2(0, 0),
            new Vector2(0, 0),
            Color.RED, 5, 0.1
        ));

        manager.update(0.2);

        check("External particles not recycled",
            manager.getPooledParticleCount() == 0);
    }

    private static void testParticleRendering(){
        System.out.println("\n===== PARTICLE RENDERING =====");

        ParticleManager manager = new ParticleManager();

        manager.emitBurst(
            new Vector2(10, 10),
            Color.RED, 100, 0, 5, 10
        );

        manager.emitBurst(
            new Vector2(1000, 1000),
            Color.BLUE, 200, 0, 5, 10
        );

        manager.emitBurst(
            new Vector2(98, 50),
            Color.GREEN, 1, 0, 5, 10
        );

        BufferedImage image = new BufferedImage(
            100, 100, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        AABB viewport = new AABB(0, 0, 100, 100);

        try{
            Paint originalPaint = new GradientPaint(
                0, 0, Color.WHITE,
                100, 100, Color.BLACK
            );

            g.setPaint(originalPaint);

            Composite originalComposite = g.getComposite();

            manager.render(g, 1, viewport);

            check("Visible particles rendered",
                manager.getRenderedParticles() == 101);

            check("Offscreen particles culled",
                manager.getCulledParticles() == 200);

            check("Culling does not remove particles",
                manager.getParticleCount() == 301);

            check("Graphics paint restored",
                g.getPaint().equals(originalPaint));

            check("Graphics composite restored",
                g.getComposite().equals(originalComposite));

            manager.setParticleCullingEnabled(false);
            manager.render(g, 1, viewport);

            check("Disabled culling renders all",
                manager.getRenderedParticles() == 301);

            check("Disabled culling skips none",
                manager.getCulledParticles() == 0);

            manager.setSharedRenderingEnabled(false);
            manager.setParticleCullingEnabled(true);

            manager.render(g, 1, viewport);

            check("Non-shared rendering works",
                manager.getRenderedParticles() == 101);

            check("Non-shared culling works",
                manager.getCulledParticles() == 200);

            manager.update(11);

            check("Offscreen particles still expire",
                manager.getParticleCount() == 0);

        }finally{
            g.dispose();
        }
    }

    private static void testSpatialHash(){
        System.out.println("\n===== SPATIAL REUSE =====");

        SpatialHash hash = new SpatialHash(16);

        GameObject object = new StaticObject(
            0, 0, 10, 10
        );

        hash.insert(object);

        HashSet<GameObject> result = new HashSet<>();

        hash.queryInto(
            new AABB(0, 0, 16, 16),
            result
        );

        check("Reusable query finds object",
            result.contains(object));

        hash.queryInto(
            new AABB(100, 100, 110, 110),
            result
        );

        check("Reusable query clears previous results",
            result.isEmpty());

        hash.clear();

        check("Occupied cells cleared",
            hash.getCellCount() == 0);

        check("Cell lists pooled",
            hash.getPooledCellCount() > 0);

        hash.insert(object);

        check("Reused cells find object",
            hash.query(new AABB(0, 0, 16, 16))
                .contains(object));

        hash.clear();
        hash.clearCellPool();

        check("Cell pool cleared",
            hash.getPooledCellCount() == 0);
    }

    private static void testRenderBounds(){
        System.out.println("\n===== RENDER BOUNDS =====");

        GameObject object = new StaticObject(
            10, 20, 40, 20
        );

        AABB bounds = object.getRenderBounds(1);

        check("Unrotated bounds width",
            near(bounds.getWidth(), 40));

        check("Unrotated bounds height",
            near(bounds.getHeight(), 20));

        object.setRotation(90);

        bounds = object.getRenderBounds(1);

        check("Rotated bounds width",
            near(bounds.getWidth(), 20));

        check("Rotated bounds height",
            near(bounds.getHeight(), 40));

        object.setRotation(0);
        object.setScale(2);

        bounds = object.getRenderBounds(1);

        check("Scaled bounds width",
            near(bounds.getWidth(), 80));

        check("Scaled bounds height",
            near(bounds.getHeight(), 40));
    }

    private static void testProfiler(){
        System.out.println("\n===== PROFILER =====");

        PerformanceProfiler profiler =
            new PerformanceProfiler();

        profiler.start("test");
        profiler.end("test");

        check("First measurement",
            profiler.getSampleCount("test") == 1);

        profiler.start("test");
        profiler.end("test");

        check("Multiple measurements",
            profiler.getSampleCount("test") == 2);

        check("Average is nonnegative",
            profiler.getAverageTimeMillis("test") >= 0);

        check("Maximum >= average",
            profiler.getMaxTimeMillis("test") >=
            profiler.getAverageTimeMillis("test"));

        profiler.start("cancelled");
        profiler.cancel("cancelled");

        check("Cancelled measurement stopped",
            !profiler.isRunning("cancelled"));

        check("Cancelled measurement not recorded",
            profiler.getSampleCount("cancelled") == 0);

        profiler.resetStatistics();

        check("Statistics reset",
            profiler.getSampleCount("test") == 0);

        profiler.setEnabled(false);
        profiler.start("disabled");
        profiler.end("disabled");

        check("Disabled profiler records nothing",
            profiler.getSampleCount("disabled") == 0);
    }
}
