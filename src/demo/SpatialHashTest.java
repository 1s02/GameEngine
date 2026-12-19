package demo;

import engine.collision.AABB;
import engine.collision.CircleCollider;
import engine.core.GameObject;
import engine.core.StaticObject;
import engine.math.Vector2;
import engine.spatial.SpatialHash;

import java.util.HashSet;

public class SpatialHashTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args){
        testAABB();
        testColliderBounds();
        testSpatialHash();

        System.out.println("\n===== FINAL RESULTS =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if(failed == 0){
            System.out.println("ALL TESTS PASSED");
        }else{
            throw new AssertionError("Spatial tests failed");
        }
    }

    private static void check(String name, boolean condition){
        if(condition){
            passed++;
            System.out.println("[PASS] " + name);
        }else{
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void checkDouble(String name, double actual, double expected){
        check(name, Math.abs(actual - expected) <= 1e-9);
    }

    private static void checkBounds(String name, AABB actual,
                                    double minX, double minY,
                                    double maxX, double maxY){
        check(name,
            Math.abs(actual.getMinX() - minX) <= 1e-9 &&
            Math.abs(actual.getMinY() - minY) <= 1e-9 &&
            Math.abs(actual.getMaxX() - maxX) <= 1e-9 &&
            Math.abs(actual.getMaxY() - maxY) <= 1e-9
        );
    }

    private static void checkException(String name, Runnable action){
        try{
            action.run();
            check(name, false);
        }catch(IllegalArgumentException e){
            check(name, true);
        }
    }

    private static void testAABB(){
        System.out.println("\n===== AABB =====");

        AABB a = new AABB(0, 0, 100, 100);
        AABB b = new AABB(50, 50, 150, 150);
        AABB c = new AABB(200, 200, 300, 300);

        check("Overlapping bounds", a.overlaps(b));
        check("Separated bounds", !a.overlaps(c));

        check("Touching boundaries",
            a.overlaps(new AABB(100, 0, 200, 100)));

        check("Point inside",
            a.contains(new Vector2(25, 25)));

        check("Point outside",
            !a.contains(new Vector2(120, 25)));

        check("Point on boundary",
            a.contains(new Vector2(100, 100)));

        check("Contains smaller AABB",
            a.contains(new AABB(20, 20, 80, 80)));

        check("Does not contain overlapping AABB",
            !a.contains(b));

        checkBounds("Union", a.union(b),
            0, 0, 150, 150);

        checkBounds("Expansion", a.expand(10),
            -10, -10, 110, 110);

        checkBounds("Translation",
            a.translate(new Vector2(20, 30)),
            20, 30, 120, 130);

        checkDouble("Width", a.getWidth(), 100);
        checkDouble("Height", a.getHeight(), 100);
        checkDouble("Area", a.getArea(), 10000);
        checkDouble("Perimeter", a.getPerimeter(), 400);

        checkDouble("Center X", a.getCenter().getX(), 50);
        checkDouble("Center Y", a.getCenter().getY(), 50);

        check("Finite bounds", a.isFinite());

        checkBounds("Zero-size bounds",
            new AABB(10, 10, 10, 10),
            10, 10, 10, 10);

        checkException("Invalid dimensions",
            () -> new AABB(100, 100, 0, 0));

        checkException("Non-finite dimensions",
            () -> new AABB(Double.NaN, 0, 100, 100));

        checkException("Negative expansion",
            () -> a.expand(-10));

        checkException("Null displacement",
            () -> a.translate(null));
    }

    private static void testColliderBounds(){
        System.out.println("\n===== COLLIDER BOUNDS =====");

        GameObject box = new StaticObject(100, 100, 40, 60);

        checkBounds("Box bounds",
            box.getCollider().getAABB(),
            100, 100, 140, 160);

        box.getCollider().setOffset(new Vector2(10, 5));

        checkBounds("Box offset",
            box.getCollider().getAABB(),
            110, 105, 150, 165);

        box.setPosition(new Vector2(200, 200));

        checkBounds("Moved box",
            box.getCollider().getAABB(),
            210, 205, 250, 265);

        GameObject circle = new StaticObject(100, 100, 40, 40);
        circle.setCollider(new CircleCollider(circle, 20));

        checkBounds("Circle bounds",
            circle.getCollider().getAABB(),
            80, 80, 120, 120);

        circle.getCollider().setOffset(new Vector2(10, 5));

        checkBounds("Circle offset",
            circle.getCollider().getAABB(),
            90, 85, 130, 125);
    }

    private static void testSpatialHash(){
        System.out.println("\n===== SPATIAL HASH =====");

        SpatialHash hash = new SpatialHash(50);

        checkDouble("Cell size", hash.getCellSize(), 50);
        check("Initially empty", hash.getCellCount() == 0);

        GameObject a = new StaticObject(10, 10, 20, 20);
        GameObject b = new StaticObject(35, 35, 20, 20);
        GameObject c = new StaticObject(300, 300, 20, 20);

        hash.insert(a);
        hash.insert(b);
        hash.insert(c);

        HashSet<GameObject> nearby =
            hash.query(new AABB(0, 0, 49, 49));

        check("Find nearby object A", nearby.contains(a));
        check("Find nearby object B", nearby.contains(b));
        check("Exclude distant object C", !nearby.contains(c));

        check("Empty region",
            hash.query(new AABB(500, 500, 550, 550)).isEmpty());

        hash.clear();

        GameObject large = new StaticObject(10, 10, 120, 120);
        hash.insert(large);

        check("Multi-cell registration",
            hash.getCellCount() == 9);

        HashSet<GameObject> largeQuery =
            hash.query(new AABB(0, 0, 150, 150));

        check("No duplicate objects", largeQuery.size() == 1);
        check("Large object found", largeQuery.contains(large));

        check("Find object from another occupied cell",
            hash.query(new AABB(100, 100, 120, 120))
                .contains(large));

        hash.clear();

        GameObject negative = new StaticObject(-40, -40, 20, 20);
        hash.insert(negative);

        check("Negative coordinates",
            hash.query(new AABB(-49, -49, -1, -1))
                .contains(negative));

        check("Negative and positive cells remain separate",
            !hash.query(new AABB(0, 0, 49, 49))
                .contains(negative));

        hash.clear();

        GameObject boundary = new StaticObject(40, 40, 20, 20);
        hash.insert(boundary);

        check("Object crosses cell boundaries",
            hash.getCellCount() == 4);

        check("Find object across boundary",
            hash.query(new AABB(50, 50, 60, 60))
                .contains(boundary));

        hash.clear();

        GameObject inactive = new StaticObject(10, 10, 20, 20);
        inactive.setActive(false);

        hash.insert(inactive);

        check("Ignore inactive objects",
            hash.getCellCount() == 0);

        GameObject disabled = new StaticObject(10, 10, 20, 20);
        disabled.setCollisionEnabled(false);

        hash.insert(disabled);

        check("Ignore disabled colliders",
            hash.getCellCount() == 0);

        hash.insert(a);

        check("Static objects are registered",
            hash.query(new AABB(0, 0, 49, 49)).contains(a));

        hash.clear();

        check("Clear occupied cells", hash.getCellCount() == 0);

        check("Clear query results",
            hash.query(new AABB(0, 0, 49, 49)).isEmpty());

        checkException("Zero cell size",
            () -> new SpatialHash(0));

        checkException("Negative cell size",
            () -> new SpatialHash(-50));

        checkException("Non-finite cell size",
            () -> new SpatialHash(Double.POSITIVE_INFINITY));

        checkException("Null object",
            () -> hash.insert(null));

        checkException("Null query bounds",
            () -> hash.query(null));
    }
}