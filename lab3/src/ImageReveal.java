import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImageReveal extends JFrame {
    private BufferedImage originalImage1, originalImage2;
    private ImagePanel panel1, panel2;

    public ImageReveal() {
        setTitle("Проявление изображения...");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));
        setSize(800, 400);
        setLocationRelativeTo(null);

        originalImage1 = ImageLoader.loadOrCreateImage("src/img.jpg", Color.RED);
        originalImage2 = ImageLoader.loadOrCreateImage("src/img.jpg", Color.BLUE);

        BufferedImage displayImage1 = ImageLoader.createWhiteImage(originalImage1.getWidth(), originalImage1.getHeight());
        BufferedImage displayImage2 = ImageLoader.createWhiteImage(originalImage2.getWidth(), originalImage2.getHeight());

        panel1 = new ImagePanel(displayImage1);
        panel2 = new ImagePanel(displayImage2);
        add(panel1);
        add(panel2);

        startRevealEffect();
    }

    private void startRevealEffect() {
        Thread thread1 = new Thread(new RevealTask(panel1, originalImage1, 1000), "RevealThread1");
        Thread thread2 = new Thread(new RevealTask(panel2, originalImage2, 100000), "RevealThread2");
        thread1.start();
        thread2.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ImageReveal frame = new ImageReveal();
            frame.setVisible(true);
        });
    }
}