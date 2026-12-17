package engine.assets;
import java.awt.image.BufferedImage;

public class SpriteSheet {
    private BufferedImage sheet;

    public SpriteSheet(BufferedImage sheet){
        if(sheet == null) throw new IllegalArgumentException("Sheet can't be empty");
        this.sheet = sheet;
    }

    public BufferedImage getSprite(int x, int y, int width, int height){
        if(x< 0 || y<0 || width <=0 || height<=0) throw new IllegalArgumentException("Invalid Dimenstions");
        if (x + width > sheet.getWidth() || y + height > sheet.getHeight()) throw new IllegalArgumentException("Sprite exceeds sheet boundaries");
        return sheet.getSubimage(x,y,width,height);
    }

    public BufferedImage[] getFrames(int row, int frameCount, int frameWidth, int frameHeight){
        if(row<0 || frameCount <= 0 || frameWidth <= 0 || frameHeight <=0)throw new IllegalArgumentException("Invalid Dimensions");
        BufferedImage[] sheets = new BufferedImage[frameCount];
        for(int i = 0; i < frameCount; i++){
            sheets[i] = getSprite(frameWidth*i,frameHeight*row,frameWidth,frameHeight);
        }
        return sheets;
    }
}
