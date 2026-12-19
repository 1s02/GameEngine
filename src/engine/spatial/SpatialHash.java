package engine.spatial;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.HashSet;
import engine.core.GameObject;
import engine.collision.AABB;

public class SpatialHash {
    private final double cellSize;
    private final HashMap<Long, ArrayList<GameObject>> cells = new HashMap<>();
    private static final long MAX_CELLS_PER_OPERATION = 4096;

    public SpatialHash(double cellSize){
        if(cellSize <= 0 || !Double.isFinite(cellSize)) throw new IllegalArgumentException("Invalid cell size");
        this.cellSize = cellSize;
    }

    private int getCellCoordinate(double coordinate){
        if(!Double.isFinite(coordinate)) throw new IllegalArgumentException("Invalid coordinate");
        double cellCoord = Math.floor(coordinate/cellSize);
        if(cellCoord < Integer.MIN_VALUE || cellCoord >= Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid cell coordinate");
        return (int) cellCoord;
    }

    private void validateCellRange(int minCellX, int minCellY,int maxCellX, int maxCellY){
        long width = (long) maxCellX - minCellX + 1;
        long height = (long) maxCellY - minCellY + 1;
        if(width <= 0 || height <= 0 || width > MAX_CELLS_PER_OPERATION || height > MAX_CELLS_PER_OPERATION) throw new IllegalArgumentException("Max cells exceeded");
        if(width*height > MAX_CELLS_PER_OPERATION) throw new IllegalArgumentException("Max cells exceeded");
    }

    private long getCellKey(int x, int y){
        return ((long)x << 32) | (y & 0xFFFFFFFFL);
    }

    public void insert(GameObject object){
        if(object == null) throw new IllegalArgumentException("Invalid object");
        if(!object.getCollisionEnabled() || !object.getActive()) return;
        AABB bounds = object.getCollider().getAABB();
        int minCellX = getCellCoordinate(bounds.getMinX());
        int minCellY = getCellCoordinate(bounds.getMinY());
        int maxCellX = getCellCoordinate(bounds.getMaxX());
        int maxCellY = getCellCoordinate(bounds.getMaxY());
        validateCellRange(minCellX, minCellY,maxCellX, maxCellY);
        for(int x = minCellX; x <= maxCellX; x++){
            for(int y = minCellY; y <= maxCellY; y++){
                long key = getCellKey(x,y);
                cells.computeIfAbsent(key, k -> new ArrayList<>()).add(object);
            }
        }
    }

    public HashSet<GameObject> query(AABB bounds){
        if(bounds == null) throw new IllegalArgumentException("Invalid bounds");
        HashSet<GameObject> objects = new HashSet<>();
        int minCellX = getCellCoordinate(bounds.getMinX());
        int minCellY = getCellCoordinate(bounds.getMinY());
        int maxCellX = getCellCoordinate(bounds.getMaxX());
        int maxCellY = getCellCoordinate(bounds.getMaxY());
        validateCellRange(minCellX, minCellY,maxCellX, maxCellY);
        for(int x = minCellX; x <= maxCellX; x++){
            for(int y = minCellY; y <= maxCellY; y++){
                ArrayList<GameObject> objectList = cells.get(getCellKey(x,y));
                if(objectList != null) objects.addAll(objectList);
            }
        }
        return objects;
    }

    public void clear(){cells.clear();}
    public int getCellCount(){return cells.size();}
    public double getCellSize(){return cellSize;}
    public long getMaxCellsPerOperation(){return MAX_CELLS_PER_OPERATION;}
}