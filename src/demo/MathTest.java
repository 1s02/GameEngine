package demo;

import engine.math.*;

public class MathTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args){
        testVector2();
        testMathUtils();
        testMatrix2();
        testMatrix3();
        testTransform2D();

        System.out.println("\n===== FINAL RESULTS =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if(failed == 0){
            System.out.println("ALL TESTS PASSED");
        }else{
            throw new AssertionError("Mathematical tests failed");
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

    private static void checkVector(String name, Vector2 actual, Vector2 expected){
        check(name,
            Math.abs(actual.getX() - expected.getX()) <= 1e-9 &&
            Math.abs(actual.getY() - expected.getY()) <= 1e-9
        );
    }

    private static void checkException(String name, Runnable action,
                                       Class<? extends Throwable> expected){
        try{
            action.run();
            check(name, false);
        }catch(RuntimeException e){
            check(name, expected.isInstance(e));
        }
    }

    private static void testVector2(){
        System.out.println("\n===== VECTOR2 =====");

        Vector2 a = new Vector2(3, 4);
        Vector2 b = new Vector2(1, 2);

        checkVector("Addition", a.add(b), new Vector2(4, 6));
        checkVector("Subtraction", a.subtract(b), new Vector2(2, 2));
        checkVector("Multiplication", a.multiply(2), new Vector2(6, 8));
        checkVector("Division", a.divide(2), new Vector2(1.5, 2));

        checkDouble("Magnitude", a.magnitude(), 5);
        checkDouble("Magnitude squared", a.magnitudeSquared(), 25);

        checkVector("Normalization", a.normalize(), new Vector2(0.6, 0.8));
        checkVector("Zero normalization",
            new Vector2(0, 0).normalize(), new Vector2(0, 0));

        checkDouble("Dot product", a.dot(b), 11);
        checkDouble("Cross product", a.cross(b), 2);

        checkVector("Negation", a.negate(), new Vector2(-3, -4));
        checkVector("Perpendicular", a.perpendicular(), new Vector2(-4, 3));

        checkVector("Rotation",
            new Vector2(1, 0).rotate(Math.PI / 2),
            new Vector2(0, 1));

        checkDouble("Angle", new Vector2(0, 1).angle(), Math.PI / 2);

        checkDouble("Angle between",
            new Vector2(1, 0).angleBetween(new Vector2(1, 1)),
            Math.PI / 4);

        checkVector("Projection",
            a.project(new Vector2(1, 0)),
            new Vector2(3, 0));

        checkVector("Reflection",
            new Vector2(1, -1).reflect(new Vector2(0, 2)),
            new Vector2(1, 1));

        checkDouble("Distance", a.distance(new Vector2(0, 0)), 5);
        checkDouble("Distance squared", a.distanceSquared(new Vector2(0, 0)), 25);

        checkVector("Interpolation",
            new Vector2(0, 0).lerp(new Vector2(10, 20), 0.5),
            new Vector2(5, 10));

        check("Zero vector", new Vector2(0, 0).isZero());
        check("Finite vector", a.isFinite());
        check("Invalid vector", !new Vector2(Double.NaN, 0).isFinite());

        Vector2 copy = a.copy();
        copy.setX(100);

        checkDouble("Independent copy", a.getX(), 3);

        checkException("Division by zero",
            () -> a.divide(0), IllegalArgumentException.class);

        checkException("Zero reflection normal",
            () -> a.reflect(new Vector2(0, 0)),
            IllegalArgumentException.class);
    }

    private static void testMathUtils(){
        System.out.println("\n===== MATHUTILS =====");

        checkDouble("Clamp maximum", MathUtils.clamp(15, 0, 10), 10);
        checkDouble("Clamp minimum", MathUtils.clamp(-5, 0, 10), 0);
        checkDouble("Clamp inside range", MathUtils.clamp(5, 0, 10), 5);

        checkDouble("Lerp", MathUtils.lerp(0, 100, 0.5), 50);
        checkDouble("Inverse lerp", MathUtils.inverseLerp(0, 100, 25), 0.25);

        check("Approximate equality",
            MathUtils.approximatelyEqual(0.1 + 0.2, 0.3));

        checkDouble("Negative angle",
            MathUtils.normalizeAngle(-Math.PI), Math.PI);

        checkDouble("Large angle",
            MathUtils.normalizeAngle(3 * Math.PI), Math.PI);

        checkDouble("Move towards positive",
            MathUtils.moveTowards(0, 10, 3), 3);

        checkDouble("Move towards negative",
            MathUtils.moveTowards(10, 0, 3), 7);

        checkDouble("Prevent overshooting",
            MathUtils.moveTowards(8, 10, 5), 10);

        checkDouble("Smoothstep",
            MathUtils.smoothstep(0, 100, 0.25), 15.625);

        checkException("Invalid clamp range",
            () -> MathUtils.clamp(5, 10, 0),
            IllegalArgumentException.class);

        checkException("Invalid angle",
            () -> MathUtils.normalizeAngle(Double.NaN),
            IllegalArgumentException.class);

        checkException("Invalid maxDelta",
            () -> MathUtils.moveTowards(0, 10, -1),
            IllegalArgumentException.class);
    }

    private static void testMatrix2(){
        System.out.println("\n===== MATRIX2 =====");

        Matrix2 a = new Matrix2(1, 2, 3, 4);
        Matrix2 b = new Matrix2(5, 6, 7, 8);

        checkVector("Identity",
            Matrix2.identity().multiply(new Vector2(3, 4)),
            new Vector2(3, 4));

        checkVector("Rotation",
            Matrix2.rotation(Math.PI / 2).multiply(new Vector2(1, 0)),
            new Vector2(0, 1));

        checkVector("Scaling",
            Matrix2.scale(2, 3).multiply(new Vector2(4, 5)),
            new Vector2(8, 15));

        checkDouble("Determinant", a.determinant(), -2);

        checkVector("Matrix-vector multiplication",
            a.multiply(new Vector2(2, 3)),
            new Vector2(8, 18));

        Matrix2 result = a.multiply(b);

        checkDouble("Multiplication m00", result.getM00(), 19);
        checkDouble("Multiplication m01", result.getM01(), 22);
        checkDouble("Multiplication m10", result.getM10(), 43);
        checkDouble("Multiplication m11", result.getM11(), 50);

        Matrix2 inverse = a.multiply(a.inverse());

        checkDouble("Inverse m00", inverse.getM00(), 1);
        checkDouble("Inverse m01", inverse.getM01(), 0);
        checkDouble("Inverse m10", inverse.getM10(), 0);
        checkDouble("Inverse m11", inverse.getM11(), 1);

        checkDouble("Transpose", a.transpose().getM01(), 3);
        checkDouble("Addition", a.add(b).getM00(), 6);
        checkDouble("Subtraction", a.subtract(b).getM00(), -4);
        checkDouble("Scalar multiplication", a.multiply(2).getM11(), 8);

        check("Finite matrix", a.isFinite());

        checkException("Singular matrix",
            () -> new Matrix2(1, 2, 2, 4).inverse(),
            IllegalStateException.class);
    }

    private static void testMatrix3(){
        System.out.println("\n===== MATRIX3 =====");

        Vector2 point = new Vector2(3, 4);

        checkVector("Identity",
            Matrix3.identity().transformPoint(point), point);

        checkVector("Translation",
            Matrix3.translation(10, 20).transformPoint(point),
            new Vector2(13, 24));

        checkVector("Direction ignores translation",
            Matrix3.translation(10, 20).transformDirection(point),
            point);

        checkVector("Rotation",
            Matrix3.rotation(Math.PI / 2)
                .transformPoint(new Vector2(1, 0)),
            new Vector2(0, 1));

        checkVector("Scaling",
            Matrix3.scale(2, 3).transformPoint(new Vector2(4, 5)),
            new Vector2(8, 15));

        checkDouble("Identity determinant",
            Matrix3.identity().determinant(), 1);

        checkDouble("Scale determinant",
            Matrix3.scale(2, 3).determinant(), 6);

        Matrix3 transform = Matrix3.translation(10, 20)
            .multiply(Matrix3.rotation(Math.PI / 2))
            .multiply(Matrix3.scale(2, 1));

        checkVector("Combined transformation",
            transform.transformPoint(new Vector2(1, 0)),
            new Vector2(10, 22));

        Vector2 transformed = transform.transformPoint(point);

        checkVector("Inverse transformation",
            transform.inverse().transformPoint(transformed),
            point);

        Matrix3 general = new Matrix3(
            1, 2, 3,
            0, 1, 4,
            5, 6, 0
        );

        checkDouble("General determinant", general.determinant(), 1);

        Matrix3 identity = general.multiply(general.inverse());

        checkDouble("Inverse m00", identity.getM00(), 1);
        checkDouble("Inverse m01", identity.getM01(), 0);
        checkDouble("Inverse m02", identity.getM02(), 0);
        checkDouble("Inverse m10", identity.getM10(), 0);
        checkDouble("Inverse m11", identity.getM11(), 1);
        checkDouble("Inverse m12", identity.getM12(), 0);
        checkDouble("Inverse m20", identity.getM20(), 0);
        checkDouble("Inverse m21", identity.getM21(), 0);
        checkDouble("Inverse m22", identity.getM22(), 1);

        check("Finite matrix", general.isFinite());

        check("Invalid matrix", !new Matrix3(
            1, 0, 0,
            0, 1, 0,
            Double.NaN, 0, 1
        ).isFinite());

        checkException("Singular matrix",
            () -> Matrix3.scale(0, 1).inverse(),
            IllegalStateException.class);
    }

    private static void testTransform2D(){
        System.out.println("\n===== TRANSFORM2D =====");

        Transform2D t = new Transform2D();
        Vector2 point = new Vector2(3, 4);

        checkVector("Default transformation",
            t.transformPoint(point), point);

        Matrix3 first = t.getMatrix();
        Matrix3 second = t.getMatrix();

        check("Matrix caching", first == second);

        t.setPosition(new Vector2(10, 20));

        check("Cache invalidation", first != t.getMatrix());

        checkVector("Position transformation",
            t.transformPoint(point), new Vector2(13, 24));

        t.setRotation(Math.PI / 2);
        t.setScale(new Vector2(2, 1));

        checkVector("Combined transformation",
            t.transformPoint(new Vector2(1, 0)),
            new Vector2(10, 22));

        checkVector("Inverse point",
            t.inverseTransformPoint(t.transformPoint(point)),
            point);

        checkVector("Inverse direction",
            t.inverseTransformDirection(t.transformDirection(point)),
            point);

        Vector2 external = t.getPosition();
        external.setX(999);

        checkDouble("Defensive getter", t.getPosition().getX(), 10);

        Vector2 supplied = new Vector2(50, 60);
        t.setPosition(supplied);
        supplied.setX(999);

        checkDouble("Defensive setter", t.getPosition().getX(), 50);

        Transform2D copy = t.copy();
        copy.setPosition(new Vector2(100, 100));

        checkDouble("Independent copy", t.getPosition().getX(), 50);

        t.reset();

        checkVector("Reset position", t.getPosition(), new Vector2(0, 0));
        checkVector("Reset scale", t.getScale(), new Vector2(1, 1));
        checkDouble("Reset rotation", t.getRotation(), 0);

        t.translate(new Vector2(5, 10));
        t.rotate(Math.PI / 2);
        t.scaleBy(2, 3);

        checkVector("Translate", t.getPosition(), new Vector2(5, 10));
        checkDouble("Rotate", t.getRotation(), Math.PI / 2);
        checkVector("Scale by", t.getScale(), new Vector2(2, 3));

        check("Finite transformation", t.isFinite());

        checkException("Invalid position",
            () -> t.setPosition(null),
            IllegalArgumentException.class);

        checkException("Invalid rotation",
            () -> t.setRotation(Double.NaN),
            IllegalArgumentException.class);

        t.setScale(new Vector2(0, 1));

        checkException("Non-invertible transformation",
            () -> t.getInverseMatrix(),
            IllegalStateException.class);
    }
}