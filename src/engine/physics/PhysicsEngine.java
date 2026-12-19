package engine.physics;
import java.util.ArrayList;
import engine.collision.BoxCollider;
import engine.collision.CircleCollider;
import engine.core.GameObject;
import engine.math.Vector2;
import engine.spatial.SpatialHash;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Arrays;
import engine.collision.AABB;

public class PhysicsEngine {
    private Vector2 gravity = new Vector2(0,1080);
    private double bounceThreshold = 30;
    private long potentialPairs = 0;
    private long filteredPairs = 0;
    private long collisionChecks = 0;
    private long collisionsDetected = 0;
    private long collisionsResolved = 0;
    private SpatialHash spatialHash = new SpatialHash(64);
    private boolean spatialHashEnabled = true;
    private long broadPhaseCandidates = 0;
    private long occupiedCells = 0;
    private final IdentityHashMap<GameObject, Integer> spatialIndices = new IdentityHashMap<>();
    private final HashSet<GameObject> nearbyObjects =new HashSet<>();
    private AABB[] spatialBounds = new AABB[0];
    private int[] spatialCandidates = new int[0];

    public boolean isCircleColliding(CircleCollider a, CircleCollider b){
        Vector2 centerA = a.getCenter();
        Vector2 centerB = b.getCenter();
        double distance = centerA.subtract(centerB).magnitude();
        double totalRadius = a.getRadius() + b.getRadius();
        return distance < totalRadius;
    }

    public Vector2 getCircleCollisionNormal(CircleCollider a, CircleCollider b){
        if(!isCircleColliding(a, b)) return new Vector2(0,0);
        Vector2 diff = b.getCenter().subtract(a.getCenter());
        if(diff.magnitude() == 0) return new Vector2(1,0);
        return diff.normalize();
    }

    public double getCirclePenetration(CircleCollider a, CircleCollider b){
        if(!isCircleColliding(a, b)) return 0;
        Vector2 diff = b.getCenter().subtract(a.getCenter());
        return a.getRadius() + b.getRadius() - diff.magnitude();
    }

    public boolean isCircleBoxColliding(CircleCollider circle, BoxCollider box){
        Vector2 closestPoint = new Vector2(Math.max(box.getLeft(),Math.min(circle.getCenter().getX(),box.getRight())),Math.max(box.getTop(),Math.min(circle.getCenter().getY(),box.getBottom())));
        return circle.getCenter().subtract(closestPoint).magnitude() < circle.getRadius();
    }

    public Vector2 getCircleBoxNormal(CircleCollider circle, BoxCollider box){
        if(!isCircleBoxColliding(circle, box)) return new Vector2(0,0);
        Vector2 closestPoint = new Vector2(Math.max(box.getLeft(),Math.min(circle.getCenter().getX(),box.getRight())),Math.max(box.getTop(),Math.min(circle.getCenter().getY(),box.getBottom())));
        Vector2 diff = closestPoint.subtract(circle.getCenter());
        if (diff.magnitude() == 0) {
            double left = circle.getCenter().getX() - box.getLeft();
            double right = box.getRight() - circle.getCenter().getX();
            double top = circle.getCenter().getY() - box.getTop();
            double bottom = box.getBottom() - circle.getCenter().getY();
            double min = Math.min(Math.min(left, right), Math.min(top, bottom));
            if (min == left) return new Vector2(1, 0);
            if (min == right) return new Vector2(-1, 0);
            if (min == top) return new Vector2(0, 1);
            return new Vector2(0, -1);
        }
        return diff.normalize();
    }

    public double getCircleBoxPenetration(CircleCollider circle, BoxCollider box){
        if(!isCircleBoxColliding(circle, box)) return 0;
        Vector2 closestPoint = new Vector2(Math.max(box.getLeft(),Math.min(circle.getCenter().getX(),box.getRight())),Math.max(box.getTop(),Math.min(circle.getCenter().getY(),box.getBottom())));
        Vector2 diff = closestPoint.subtract(circle.getCenter());
        if (diff.magnitude() == 0) {
            double left = circle.getCenter().getX() - box.getLeft();
            double right = box.getRight() - circle.getCenter().getX();
            double top = circle.getCenter().getY() - box.getTop();
            double bottom = box.getBottom() - circle.getCenter().getY();
            double min = Math.min(Math.min(left, right), Math.min(top, bottom));
            return circle.getRadius() + min;
        }
        return circle.getRadius() - diff.magnitude();
    }
    
    public void applyForces(GameObject object, double deltaTime){
        if(!object.isStatic()){
            object.setVelocity(object.getVelocity().add(object.getForce().multiply(object.getInverseMass()).multiply(deltaTime)));
            object.clearForces();
        }
    }

    public void applyGravity(GameObject object, double deltaTime){
        if(!object.isStatic() && object.getGravityEnabled())
        object.setVelocity(object.getVelocity().add(gravity.multiply(deltaTime)));
    }

    public void applyAcceleration(GameObject object, double deltaTime){
        object.setVelocity(object.getVelocity().add(object.getAcceleration().multiply(deltaTime)));
    }

    public void applyVelocity(GameObject object, double deltaTime){
        object.setPosition(object.getPosition().add(object.getVelocity().multiply(deltaTime)));
    }

    public void applyFriction(GameObject object, double deltaTime) {
        Vector2 velocity = object.getVelocity();
        velocity.setX(velocity.getX() * Math.pow(object.getFriction(), deltaTime * 60));
        if (Math.abs(velocity.getX()) < 0.6) {
            velocity.setX(0);
        }
    }

    public void applyMaxSpeed(GameObject object) {
        Vector2 velocity = object.getVelocity();
        if (velocity.getX() > object.getMaxSpeed())
            velocity.setX(object.getMaxSpeed());
        else if (velocity.getX() < -object.getMaxSpeed())
            velocity.setX(-object.getMaxSpeed());
    }



    public boolean applyGroundCollision(GameObject object, double groundLevel) {
        Vector2 position = object.getPosition();
        Vector2 velocity = object.getVelocity();
        if (object.getCollider() instanceof BoxCollider){
        BoxCollider box = (BoxCollider)object.getCollider();
            if (box.getBottom() >= groundLevel) {
                position.setY(groundLevel - box.getHeight() - box.getOffset().getY());
                if (velocity.getY() > 0) {
                    velocity.setY(-velocity.getY() * object.getRestitution());
                    if (Math.abs(velocity.getY()) < bounceThreshold) {
                        velocity.setY(0);
                    }
                }
                return velocity.getY() == 0;
            }
        }
        if (object.getCollider() instanceof CircleCollider){
            CircleCollider circle = (CircleCollider)object.getCollider();
            if (circle.getBottom() >= groundLevel) {
                position.setY(groundLevel - circle.getRadius() - circle.getOffset().getY());
                if (velocity.getY() > 0) {
                    velocity.setY(-velocity.getY() * object.getRestitution());
                    if (Math.abs(velocity.getY()) < bounceThreshold) {
                        velocity.setY(0);
                    }
                }
                return velocity.getY() == 0;
            }
        }
        return false;
    }

    public void applyCeilingCollision(GameObject object){
        Vector2 position = object.getPosition();
        Vector2 velocity = object.getVelocity();
        if (object.getCollider() instanceof BoxCollider){
        BoxCollider box = (BoxCollider)object.getCollider();
            if (box.getTop() <= 0) {
                position.setY(-box.getOffset().getY());
                if (velocity.getY() < 0) {
                    velocity.setY(-velocity.getY() * object.getRestitution());
                    if (Math.abs(velocity.getY()) < bounceThreshold) {
                        velocity.setY(0);
                    }
                }
            }
        }
        if (object.getCollider() instanceof CircleCollider){
            CircleCollider circle = (CircleCollider)object.getCollider();
            if (circle.getTop() <= 0) {
                position.setY(circle.getRadius() - circle.getOffset().getY());
                if (velocity.getY() < 0) {
                    velocity.setY(-velocity.getY() * object.getRestitution());
                    if (Math.abs(velocity.getY()) < bounceThreshold) {
                        velocity.setY(0);
                    }
                }
            }
        }
    }

    public void applyHorizontalBounds(GameObject object, double worldWidth) {
        Vector2 position = object.getPosition();
        Vector2 velocity = object.getVelocity();
        if (object.getCollider() instanceof BoxCollider){
            BoxCollider box = (BoxCollider)object.getCollider();
            if (box.getRight() >= worldWidth) {
                position.setX(worldWidth - box.getWidth() - box.getOffset().getX());;
                if (velocity.getX() > 0) {
                    double bounce = -velocity.getX() * object.getRestitution();
                    velocity.setX(Math.abs(bounce) < bounceThreshold ? 0 : bounce);
                }
            }
            else if (box.getLeft() <= 0) {
                position.setX(-box.getOffset().getX());
                if (velocity.getX() < 0) {
                    double bounce = -velocity.getX() * object.getRestitution();
                    velocity.setX(Math.abs(bounce) < bounceThreshold ? 0 : bounce);
                }
            }
        }
        else if(object.getCollider() instanceof CircleCollider){
            CircleCollider circle = (CircleCollider)object.getCollider();
            if (circle.getRight() >= worldWidth) {
                position.setX(worldWidth - circle.getRadius() - circle.getOffset().getX());;
                if (velocity.getX() > 0) {
                    double bounce = -velocity.getX() * object.getRestitution();
                    velocity.setX(Math.abs(bounce) < bounceThreshold ? 0 : bounce);
                }
            }
            else if (circle.getLeft() <= 0) {
                position.setX(circle.getRadius()-circle.getOffset().getX());
                if (velocity.getX() < 0) {
                    double bounce = -velocity.getX() * object.getRestitution();
                    velocity.setX(Math.abs(bounce) < bounceThreshold ? 0 : bounce);
                }
            }
        }
    }

    public boolean isColliding(GameObject a, GameObject b) {
        if (a.getCollider() instanceof BoxCollider && b.getCollider() instanceof BoxCollider) {
            BoxCollider boxA = (BoxCollider) a.getCollider();
            BoxCollider boxB = (BoxCollider) b.getCollider();
            return boxA.getRight() > boxB.getLeft() &&
            boxA.getLeft() < boxB.getRight()&&
            boxA.getBottom()> boxB.getTop() &&
            boxA.getTop() < boxB.getBottom();
        }
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof CircleCollider) return isCircleColliding((CircleCollider)a.getCollider(),(CircleCollider)b.getCollider());
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof BoxCollider) return isCircleBoxColliding((CircleCollider)a.getCollider(),(BoxCollider)b.getCollider());
        else if(a.getCollider() instanceof BoxCollider && b.getCollider() instanceof CircleCollider) return isCircleBoxColliding((CircleCollider)b.getCollider(),(BoxCollider)a.getCollider());
        return false;
    }

    public Vector2 getOverlap(GameObject a, GameObject b) {
        if (isColliding(a, b) && a.getCollider() instanceof BoxCollider && b.getCollider() instanceof BoxCollider) {
            BoxCollider boxA = (BoxCollider) a.getCollider();
            BoxCollider boxB = (BoxCollider) b.getCollider();
            double x = Math.min(boxA.getRight() - boxB.getLeft(), boxB.getRight() - boxA.getLeft());
            double y = Math.min(boxA.getBottom() - boxB.getTop(), boxB.getBottom() - boxA.getTop());
        return new Vector2(x, y);
    }
        return new Vector2(0, 0);
    }

    public void handleCollisionsBruteForce(ArrayList<GameObject> gameObjects){
        resetCollisionStats();
        for (int i = 0; i < gameObjects.size(); i++) {
            for (int j = i + 1; j < gameObjects.size(); j++) {
                potentialPairs++;
                GameObject a = gameObjects.get(i);
                GameObject b = gameObjects.get(j);
                if(a.isStatic() && b.isStatic()){filteredPairs++; continue;}
                if(!a.getActive() || !b.getActive()){filteredPairs++; continue;}
                if(!a.getCollisionEnabled() || !b.getCollisionEnabled()){filteredPairs++; continue;}
                collisionChecks++;
                if (isColliding(a, b)) {
                    collisionsDetected++;
                    a.onCollision(b);
                    b.onCollision(a);
                    if(!a.getIsTrigger() && !b.getIsTrigger()){
                        collisionsResolved++;
                        resolveCollision(a,b);
                    }
                }
            }
        }
    }


    public void update(GameObject object, double worldHeight, double worldWidth, double deltaTime){
        if(!object.isStatic()){
            applyAcceleration(object,deltaTime);
            applyForces(object,deltaTime);
            applyGravity(object,deltaTime);
            applyMaxSpeed(object);
            if(object.getAcceleration().getX() == 0) applyFriction(object,deltaTime);
            applyVelocity(object,deltaTime);
            if(object.getWorldBoundsEnabled()){
                applyHorizontalBounds(object,worldWidth);
                object.setOnGround(applyGroundCollision(object, worldHeight));
                applyCeilingCollision(object);
            }
            else {
                object.setOnGround(false);
            }
        }
    }

    public Vector2 getCollisionNormal(GameObject a, GameObject b){
        if(!isColliding(a,b)) return new Vector2(0,0);
        if (a.getCollider() instanceof BoxCollider && b.getCollider() instanceof BoxCollider){
        BoxCollider boxA = (BoxCollider) a.getCollider();
        BoxCollider boxB = (BoxCollider) b.getCollider();
        Vector2 overlap = getOverlap(a, b);
        Vector2 centerA = boxA.getCenter();
        Vector2 centerB = boxB.getCenter();
        if (overlap.getX() < overlap.getY()) return new Vector2(centerB.getX() >= centerA.getX() ? 1 : -1, 0);
        else return new Vector2(0, centerB.getY() >= centerA.getY() ? 1 : -1);
        }
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof CircleCollider) return getCircleCollisionNormal((CircleCollider)a.getCollider(), (CircleCollider)b.getCollider());
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof BoxCollider) return getCircleBoxNormal((CircleCollider)a.getCollider(),(BoxCollider)b.getCollider());
        else if(a.getCollider() instanceof BoxCollider && b.getCollider() instanceof CircleCollider)return getCircleBoxNormal((CircleCollider)b.getCollider(),(BoxCollider)a.getCollider()).multiply(-1);
        return new Vector2(0,0);
    }

    public double getPenetrationDepth(GameObject a, GameObject b){
        if(!isColliding(a,b))return 0;

        if(a.getCollider() instanceof BoxCollider && b.getCollider() instanceof BoxCollider) return Math.min(getOverlap(a,b).getX(),getOverlap(a,b).getY());
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof CircleCollider) return getCirclePenetration((CircleCollider)a.getCollider(), (CircleCollider)b.getCollider());
        else if(a.getCollider() instanceof CircleCollider && b.getCollider() instanceof BoxCollider) return getCircleBoxPenetration((CircleCollider)a.getCollider(),(BoxCollider)b.getCollider());
        else if(a.getCollider() instanceof BoxCollider && b.getCollider() instanceof CircleCollider) return getCircleBoxPenetration((CircleCollider)b.getCollider(),(BoxCollider)a.getCollider());
        return 0;
    }

    public Vector2 getRelativeVelocity(GameObject a, GameObject b){
        return b.getVelocity().subtract(a.getVelocity());
    }

    public double getVelocityAlongNormal(GameObject a, GameObject b){
        return getRelativeVelocity(a, b).dot(getCollisionNormal(a, b));
    }

    public Vector2 getGravity(){return gravity;}
    public void setGravity(Vector2 gravity){this.gravity = gravity;}

    public double calculateCollisionImpulse(GameObject a, GameObject b){
        if(!isColliding(a, b)) return 0;
        double vn = getVelocityAlongNormal(a, b);
        double inverseMassSum = a.getInverseMass() + b.getInverseMass();
        if(vn > 0 || inverseMassSum == 0) return 0;
        double restitution = Math.max(a.getRestitution(), b.getRestitution());
        if(Math.abs(vn) < bounceThreshold) restitution = 0;
        return -(1 + restitution) * vn / inverseMassSum;
    }

    public void applyCollisionImpulse(GameObject a, GameObject b){
        if(calculateCollisionImpulse(a, b) == 0) return;
        Vector2 impulse = getCollisionNormal(a, b).multiply(calculateCollisionImpulse(a, b));
        a.applyImpulse(impulse.multiply(-1));
        b.applyImpulse(impulse);
    }

    public void correctPenetration(GameObject a, GameObject b) {
        double inverseMassSum = a.getInverseMass() + b.getInverseMass();
        if (!isColliding(a, b) || inverseMassSum == 0) return;
        Vector2 normal = getCollisionNormal(a, b);
        double penetration = getPenetrationDepth(a, b);
        Vector2 correction = normal.multiply(penetration / inverseMassSum);
        a.setPosition(a.getPosition().subtract(correction.multiply(a.getInverseMass())));
        b.setPosition(b.getPosition().add(correction.multiply(b.getInverseMass())));
    }

    public void resolveCollision(GameObject a, GameObject b){
        if(!isColliding(a,b) || (a.isStatic() && b.isStatic())) return;
        Vector2 normal = getCollisionNormal(a,b);
        applyCollisionImpulse(a,b);
        double vn = Math.abs(getRelativeVelocity(a,b).dot(normal));
        if(!a.isStatic() && normal.getY() >= 0.7 && vn <= 0.6) a.setOnGround(true);    
        if(!b.isStatic() && normal.getY() <= -0.7 && vn <= 0.6) b.setOnGround(true);
        correctPenetration(a,b);
    }

    public void resetCollisionStats(){
        potentialPairs = 0;
        filteredPairs = 0;
        collisionChecks = 0;
        collisionsDetected = 0;
        collisionsResolved = 0;
    }

    private void handleCollisionsSpatial(ArrayList<GameObject> gameObjects){
        resetCollisionStats();
        int count = gameObjects.size();
        potentialPairs = (long)count * (count - 1) / 2;
        spatialHash.clear();
        spatialIndices.clear();
        nearbyObjects.clear();
        ensureSpatialCapacity(count);

        try{
            for(int i = 0; i < count; i++){
                GameObject object = gameObjects.get(i);
                spatialIndices.put(object, i);
                spatialBounds[i] = null;
                if(!object.getActive() || !object.getCollisionEnabled()) continue;            
                AABB bounds = object.getCollider().getAABB();
                spatialBounds[i] = bounds;
                spatialHash.insert(object, bounds);
            }
            occupiedCells = spatialHash.getCellCount();
            for(int i = 0; i < count; i++){
                GameObject a = gameObjects.get(i);
                if(spatialBounds[i] == null || !a.getActive() || !a.getCollisionEnabled()) continue;
                spatialHash.queryInto(spatialBounds[i],nearbyObjects);
                int candidateCount = 0;
                for(GameObject b : nearbyObjects){
                    int j = spatialIndices.get(b);
                    if(j <= i) continue;
                    if(a.isStatic() && b.isStatic()) continue;
                    spatialCandidates[candidateCount++] = j;
                }
                broadPhaseCandidates += candidateCount;
                Arrays.sort(spatialCandidates,0,candidateCount);
                for(int k = 0; k < candidateCount; k++){
                    int j = spatialCandidates[k];
                    GameObject b = gameObjects.get(j);
                    if(a.isStatic() && b.isStatic()) continue;
                    if(!a.getActive() || !b.getActive()) continue;
                    if(!a.getCollisionEnabled() || !b.getCollisionEnabled()) continue;

                    if(!a.getCollider().getAABB().overlaps(b.getCollider().getAABB())) continue;
                    collisionChecks++;
                    if(isColliding(a, b)){
                        collisionsDetected++;
                        a.onCollision(b);
                        b.onCollision(a);
                        if(!a.getIsTrigger() && !b.getIsTrigger()){
                            collisionsResolved++;
                            resolveCollision(a, b);
                        }
                    }
                }
            }
            filteredPairs = potentialPairs - collisionChecks;
        }finally{
            spatialIndices.clear();
            nearbyObjects.clear();
            Arrays.fill(spatialBounds, 0, count, null);
        }
    }

    public void handleCollisions(ArrayList<GameObject> gameObjects){
        broadPhaseCandidates = 0;
        occupiedCells = 0;
        if(spatialHashEnabled){
            try{
                handleCollisionsSpatial(gameObjects);
            }catch(IllegalArgumentException e){
                throw new IllegalStateException("Spatial collision processing failed", e);
            }
        }
        else handleCollisionsBruteForce(gameObjects);
    }

    private void ensureSpatialCapacity(int count){
        if(spatialBounds.length < count){
            spatialBounds = new AABB[count];
        }
        if(spatialCandidates.length < count){
            spatialCandidates = new int[count];
        }
    }

    public boolean isSpatialHashEnabled(){return spatialHashEnabled;}
    public void setSpatialHashEnabled(boolean enabled){spatialHashEnabled = enabled;}
    public double getSpatialCellSize(){return spatialHash.getCellSize();}
    public void setSpatialCellSize(double cellSize){spatialHash = new SpatialHash(cellSize);}
    public long getBroadPhaseCandidates(){return broadPhaseCandidates;}
    public long getOccupiedCells(){return occupiedCells;}
    public long getPotentialPairs() {return potentialPairs;}
    public long getFilteredPairs() {return filteredPairs;}
    public long getCollisionChecks() {return collisionChecks;}
    public long getCollisionsDetected() {return collisionsDetected;}
    public long getCollisionsResolved() {return collisionsResolved;}

    

}