import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;

public class RevealTask implements Runnable {
    private ImagePanel panel;
    private BufferedImage originalImage;
    private long delay;

    public RevealTask(ImagePanel panel, BufferedImage originalImage, long delay) {
        this.panel = panel;
        this.originalImage = originalImage;
        this.delay = delay;
    }

    @Override
    public void run() {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        ArrayList<Point> pixels = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pixels.add(new Point(x, y));
            }
        }
        Collections.shuffle(pixels);

        for (Point p : pixels) {
            panel.setPixel(p.x, p.y, originalImage.getRGB(p.x, p.y));
            try {
                Thread.sleep(0, (int) delay);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println(Thread.currentThread().getName() + " завершено");
    }
}