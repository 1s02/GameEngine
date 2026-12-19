
package demo;

import engine.core.GameObject;
import engine.collision.CircleCollider;
import engine.physics.PhysicsEngine;
import engine.math.Vector2;

import java.util.ArrayList;

public class CollisionTest {

    private static int passed = 0;
    private static int failed = 0;

    private static class TestBody extends GameObject {

        private int collisionCount = 0;

        public TestBody(double x, double y,
                        double width, double height) {
            super(x, y, width, height);

            setGravityEnabled(false);
            setWorldBoundsEnabled(false);
        }

        @Override
        public void update() {
        }

        @Override
        public void onCollision(GameObject other) {
            collisionCount++;
        }

        public int getCollisionCount() {
            return collisionCount;
        }
    }

    public static void main(String[] args) {

        runTests(false, 64);

        runTests(true, 64);
        runTests(true, 32);
        runTests(true, 16);
        runTests(true, 8);

        System.out.println("\n===== FINAL RESULTS =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed == 0) {
            System.out.println("ALL TESTS PASSED");
        } else {
            throw new AssertionError("Collision tests failed");
        }
    }

    private static void check(String name, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean approximatelyEqual(double a, double b) {
        return Math.abs(a - b) <= 1e-9;
    }

    private static TestBody box(double x, double y,
                                double width, double height) {
        return new TestBody(x, y, width, height);
    }

    private static TestBody circle(double x, double y,
                                   double radius) {

        TestBody body = new TestBody(
            x, y, radius * 2, radius * 2
        );

        body.setCollider(new CircleCollider(body, radius));

        return body;
    }

    private static void process(PhysicsEngine physics,
                                TestBody... bodies) {

        ArrayList<GameObject> objects = new ArrayList<>();

        for (TestBody body : bodies) {
            objects.add(body);
        }

        physics.handleCollisions(objects);
    }

    private static void runTests(boolean spatial, double cellSize) {

        PhysicsEngine physics = new PhysicsEngine();

        physics.setSpatialHashEnabled(spatial);
        physics.setSpatialCellSize(cellSize);

        System.out.println(
            "\n===== " +
            (spatial ? "SPATIAL HASH " + cellSize : "BRUTE FORCE")
            + " ====="
        );

        testBoxCollision(physics);
        testCircleCollision(physics);
        testCircleBoxCollision(physics);
        testSeparatedObjects(physics);
        testTouchingObjects(physics);
        testCellBoundary(physics);
        testNegativeCoordinates(physics);
        testStaticObjects(physics);
        testInactiveObject(physics);
        testDisabledCollider(physics);
        testTriggerCollision(physics);
        testMultiCellCollision(physics);
        testMultiplePairs(physics);
        testImpulse(physics);
        testCounters(physics);
    }

    private static void testBoxCollision(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(15, 0, 20, 20);

        process(physics, a, b);

        check("Box collision detected",
            physics.getCollisionsDetected() == 1);

        check("Box callbacks",
            a.getCollisionCount() == 1 &&
            b.getCollisionCount() == 1);

        check("Box penetration corrected",
            !physics.isColliding(a, b));
    }

    private static void testCircleCollision(PhysicsEngine physics) {

        TestBody a = circle(0, 0, 10);
        TestBody b = circle(15, 0, 10);

        process(physics, a, b);

        check("Circle collision detected",
            physics.getCollisionsDetected() == 1);

        check("Circle callbacks",
            a.getCollisionCount() == 1 &&
            b.getCollisionCount() == 1);

        check("Circle penetration corrected",
            !physics.isColliding(a, b));
    }

    private static void testCircleBoxCollision(PhysicsEngine physics) {

        TestBody a = circle(5, 10, 10);
        TestBody b = box(10, 0, 20, 20);

        b.setStatic(true);

        process(physics, a, b);

        check("Circle-box collision detected",
            physics.getCollisionsDetected() == 1);

        check("Circle-box penetration corrected",
            !physics.isColliding(a, b));

        check("Static box remains stationary",
            approximatelyEqual(b.getX(), 10) &&
            approximatelyEqual(b.getY(), 0));

        TestBody c = box(10, 0, 20, 20);
        TestBody d = circle(5, 10, 10);

        c.setStatic(true);

        process(physics, c, d);

        check("Reversed box-circle collision",
            physics.getCollisionsDetected() == 1 &&
            !physics.isColliding(c, d));
    }

    private static void testSeparatedObjects(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(200, 200, 20, 20);

        process(physics, a, b);

        check("Separated objects ignored",
            physics.getCollisionsDetected() == 0);

        check("No false callbacks",
            a.getCollisionCount() == 0 &&
            b.getCollisionCount() == 0);
    }

    private static void testTouchingObjects(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(20, 0, 20, 20);

        process(physics, a, b);

        check("Touching boxes without penetration",
            physics.getCollisionsDetected() == 0);
    }

    private static void testCellBoundary(PhysicsEngine physics) {

        double boundary = physics.getSpatialCellSize();

        TestBody a = box(boundary - 5, 0, 10, 10);
        TestBody b = box(boundary + 2, 0, 10, 10);

        process(physics, a, b);

        check("Collision across cell boundary",
            physics.getCollisionsDetected() == 1);
    }

    private static void testNegativeCoordinates(PhysicsEngine physics) {

        TestBody a = box(-30, -30, 20, 20);
        TestBody b = box(-15, -30, 20, 20);

        process(physics, a, b);

        check("Negative coordinate collision",
            physics.getCollisionsDetected() == 1);
    }

    private static void testStaticObjects(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(10, 0, 20, 20);

        a.setStatic(true);
        b.setStatic(true);

        process(physics, a, b);

        check("Static-static collision ignored",
            physics.getCollisionsDetected() == 0);
    }

    private static void testInactiveObject(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(10, 0, 20, 20);

        b.setActive(false);

        process(physics, a, b);

        check("Inactive object ignored",
            physics.getCollisionsDetected() == 0);
    }

    private static void testDisabledCollider(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(10, 0, 20, 20);

        b.setCollisionEnabled(false);

        process(physics, a, b);

        check("Disabled collider ignored",
            physics.getCollisionsDetected() == 0);
    }

    private static void testTriggerCollision(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(10, 0, 20, 20);

        b.setIsTrigger(true);

        process(physics, a, b);

        check("Trigger collision detected",
            physics.getCollisionsDetected() == 1);

        check("Trigger callbacks",
            a.getCollisionCount() == 1 &&
            b.getCollisionCount() == 1);

        check("Trigger not physically resolved",
            physics.getCollisionsResolved() == 0);

        check("Trigger positions unchanged",
            approximatelyEqual(a.getX(), 0) &&
            approximatelyEqual(b.getX(), 10));
    }

    private static void testMultiCellCollision(PhysicsEngine physics) {

        TestBody a = box(0, 0, 100, 100);
        TestBody b = box(50, 50, 100, 100);

        a.setIsTrigger(true);

        process(physics, a, b);

        check("Multi-cell collision detected once",
            physics.getCollisionsDetected() == 1);

        check("No duplicate callbacks",
            a.getCollisionCount() == 1 &&
            b.getCollisionCount() == 1);
    }

    private static void testMultiplePairs(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(5, 0, 20, 20);
        TestBody c = box(10, 0, 20, 20);

        a.setIsTrigger(true);
        b.setIsTrigger(true);
        c.setIsTrigger(true);

        process(physics, a, b, c);

        check("Three unique collision pairs",
            physics.getCollisionsDetected() == 3);

        check("Correct multiple-pair callbacks",
            a.getCollisionCount() == 2 &&
            b.getCollisionCount() == 2 &&
            c.getCollisionCount() == 2);

        check("No self-collisions",
            physics.getCollisionsDetected() <= 3);
    }

    private static void testImpulse(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(15, 0, 20, 20);

        a.setMass(1);
        b.setMass(1);

        a.setRestitution(1);
        b.setRestitution(1);

        a.setVelocity(new Vector2(100, 0));
        b.setVelocity(new Vector2(-100, 0));

        process(physics, a, b);

        check("Elastic collision velocity A",
            approximatelyEqual(a.getVelocity().getX(), -100));

        check("Elastic collision velocity B",
            approximatelyEqual(b.getVelocity().getX(), 100));

        check("Momentum conserved",
            approximatelyEqual(
                a.getVelocity().getX() * a.getMass() +
                b.getVelocity().getX() * b.getMass(),
                0
            ));
    }

    private static void testCounters(PhysicsEngine physics) {

        TestBody a = box(0, 0, 20, 20);
        TestBody b = box(10, 0, 20, 20);
        TestBody c = box(200, 200, 20, 20);

        process(physics, a, b, c);

        check("Potential pair count",
            physics.getPotentialPairs() == 3);

        check("Filtered pair consistency",
            physics.getFilteredPairs() +
            physics.getCollisionChecks() ==
            physics.getPotentialPairs());

        check("Detected collision consistency",
            physics.getCollisionsDetected() <=
            physics.getCollisionChecks());

        check("Resolved collision consistency",
            physics.getCollisionsResolved() <=
            physics.getCollisionsDetected());

        process(physics);

        check("Empty scene",
            physics.getPotentialPairs() == 0 &&
            physics.getCollisionChecks() == 0 &&
            physics.getCollisionsDetected() == 0 &&
            physics.getCollisionsResolved() == 0 &&
            physics.getBroadPhaseCandidates() == 0 &&
            physics.getOccupiedCells() == 0);
    }
}
