package engine.assets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class AssetManager {

    private HashMap<String, BufferedImage> images = new HashMap<>();
    
    public BufferedImage loadImage(String path) throws IOException{
        if(images.get(path) == null){
            BufferedImage image = ImageIO.read(new File(path));
            if (image == null) throw new IOException("Unsupported image: " + path);
            images.put(path, image);        
        }
        return images.get(path);
    }

    public void removeImage(String path){
        images.remove(path);
    }

    public void clearImages(){
        images.clear();
    }

    public int getImageCount(){
        return images.size();
    }
}