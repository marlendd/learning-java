import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageLoader {
    public static BufferedImage loadOrCreateImage(String path, Color fallbackColor) {
        try {
            return ImageIO.read(new File(path));
        } catch (Exception e) {
            System.out.println("Ошибка загрузки изображения " + path + ": " + e.getMessage());
            BufferedImage img = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = img.createGraphics();
            g2d.setColor(fallbackColor);
            g2d.fillRect(0, 0, 400, 400);
            g2d.dispose();
            return img;
        }
    }

    public static BufferedImage createWhiteImage(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return img;
    }
}