package engine.tilemap;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;

public class TileSet {
    private HashMap<Integer, BufferedImage> tiles = new HashMap<>();
    private HashSet<Integer> solidTiles = new HashSet<>();

    public TileSet(){}

    public void addTile(int id, BufferedImage image, boolean solid){
        if(id <= 0 || image == null || hasTile(id)) return;
        tiles.put(id,image);
        if(solid) solidTiles.add(id);
    }

    public BufferedImage getTile(int id){
        return tiles.get(id);
    }

    public boolean hasTile(int id){
        return tiles.containsKey(id);
    }

    public boolean isSolid(int id){
        return solidTiles.contains(id);
    }

    public void removeTile(int id){
        tiles.remove(id);
        solidTiles.remove(id);
    }

    public int getTileCount(){
        return tiles.size();
    }
}
