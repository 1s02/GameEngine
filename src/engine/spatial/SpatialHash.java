package engine.spatial;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.HashSet;
import engine.core.GameObject;
import engine.collision.AABB;
import java.util.ArrayDeque;

public class SpatialHash {
    private final double cellSize;
    private final HashMap<Long, ArrayList<GameObject>> cells = new HashMap<>();
    private static final long MAX_CELLS_PER_OPERATION = 4096;
    private final ArrayDeque<ArrayList<GameObject>> cellPool = new ArrayDeque<>();
    private static final int MAX_POOLED_CELLS = 4096;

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
        insert(object, object.getCollider().getAABB());
    }

    public void insert(GameObject object, AABB bounds){
        if(object == null || bounds == null) throw new IllegalArgumentException("Invalid object or bounds");
        if(!object.getCollisionEnabled() || !object.getActive()) return;
        
        int minCellX = getCellCoordinate(bounds.getMinX());
        int minCellY = getCellCoordinate(bounds.getMinY());
        int maxCellX = getCellCoordinate(bounds.getMaxX());
        int maxCellY = getCellCoordinate(bounds.getMaxY());
        validateCellRange(minCellX, minCellY,maxCellX, maxCellY);
        for(int x = minCellX; x <= maxCellX; x++){
            for(int y = minCellY; y <= maxCellY; y++){
                long key = getCellKey(x, y);
                ArrayList<GameObject> cell = cells.get(key);
                if(cell == null){
                    cell = acquireCell();
                    cells.put(key, cell);
                }
                cell.add(object);
            }
        }
    }

    public HashSet<GameObject> query(AABB bounds){
        HashSet<GameObject> objects = new HashSet<>();
        queryInto(bounds, objects);
        return objects;
    }

    public void queryInto(AABB bounds,HashSet<GameObject> objects){
        if(bounds == null || objects == null){
            throw new IllegalArgumentException("Invalid query");
        }
        int minCellX = getCellCoordinate(bounds.getMinX());
        int minCellY = getCellCoordinate(bounds.getMinY());
        int maxCellX = getCellCoordinate(bounds.getMaxX());
        int maxCellY = getCellCoordinate(bounds.getMaxY());
        validateCellRange(minCellX, minCellY,maxCellX, maxCellY);
        objects.clear();
        for(int x = minCellX; x <= maxCellX; x++){
            for(int y = minCellY; y <= maxCellY; y++){
                ArrayList<GameObject> objectList =
                    cells.get(getCellKey(x, y));
                if(objectList != null){
                    objects.addAll(objectList);
                }
            }
        }
    }
    private ArrayList<GameObject> acquireCell(){
        ArrayList<GameObject> cell = cellPool.pollFirst();
        return cell != null ? cell : new ArrayList<>();
    }

    public void clear(){
        for(ArrayList<GameObject> cell : cells.values()){
            cell.clear();
            if(cellPool.size() < MAX_POOLED_CELLS) cellPool.addLast(cell);
        }
        cells.clear();
    }

    public int getPooledCellCount(){return cellPool.size();}
    public void clearCellPool() {cellPool.clear();}
    public int getCellCount(){return cells.size();}
    public double getCellSize(){return cellSize;}
    public long getMaxCellsPerOperation(){return MAX_CELLS_PER_OPERATION;}
}