package engine.tilemap;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import engine.core.Engine;
import engine.core.StaticObject;
import engine.rendering.Camera;

public class TileMap {
    private int[][] tiles;
    private int rows;
    private int columns;
    private int tileSize;
    private TileSet tileSet;

    public TileMap(int rows, int columns, int tileSize, TileSet tileSet){
        if(rows <= 0 || columns <= 0 || tileSize <= 0 || tileSet == null){
            throw new IllegalArgumentException("Invalid tile map properties");
        }
        this.rows = rows;
        this.columns = columns;
        this.tileSize = tileSize;
        this.tileSet = tileSet;
        tiles = new int[rows][columns];
    }

    public void setTile(int row, int column, int id){
        if(!isValidPosition(row, column)) return;
        if(id != 0 && !tileSet.hasTile(id)) return;

        tiles[row][column] = id;
    }

    public int getTile(int row, int column){
        if(!isValidPosition(row, column)) return 0;
        return tiles[row][column];
    }

    public boolean isValidPosition(int row, int column){
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    public boolean isSolid(int row, int column){
        return tileSet.isSolid(getTile(row,column));
    }

    public double getTileX(int column){
        return tileSize * column;
    }

    public double getTileY(int row){
        return tileSize * row;
    }

    public int getColumn(double worldX){
        return (int)Math.floor(worldX / tileSize);
    }

    public int getRow(double worldY){
        return (int)Math.floor(worldY / tileSize);
    }

    public double getWorldWidth(){
        return tileSize * columns;
    }

    public double getWorldHeight(){
        return tileSize * rows;
    }

    public int getRows(){return rows;}

    public int getColumns(){return columns;}

    public int getTileSize(){return tileSize;}

    public TileSet getTileSet(){return tileSet;}

    public void render(Graphics2D g, Camera camera, int viewportWidth, int viewportHeight){
        int startColumn = Math.max(0, getColumn(camera.getRenderX()));
        int startRow = Math.max(0, getRow(camera.getRenderY()));
        int endColumn = Math.min(columns - 1,getColumn(camera.getRenderX() + viewportWidth / camera.getZoom()));
        int endRow = Math.min(rows - 1, getRow(camera.getRenderY() + viewportHeight / camera.getZoom()));
        for(int row = startRow; row <= endRow; row++){
            for(int column = startColumn; column <= endColumn; column++){
                int ids = getTile(row,column);
                if(ids == 0)continue;
                BufferedImage image = tileSet.getTile(ids);
                if(image==null)continue;
                g.drawImage(image,(int)getTileX(column),(int)getTileY(row),tileSize,tileSize,null);
            }
        }
    }

    public void generateColliders(Engine engine){
        for(int row = 0; row < rows; row++){
            for(int column = 0; column < columns; column++){
                int ids = getTile(row,column);
                if(ids == 0)continue;
                if(tileSet.isSolid(ids)){
                    StaticObject tile = new StaticObject(getTileX(column), getTileY(row), tileSize, tileSize);
                    tile.setVisible(false);
                    tile.setCollisionEnabled(true);
                    tile.setStatic(true);
                    engine.addObject(tile);
                }
           }
        }
    }

}
