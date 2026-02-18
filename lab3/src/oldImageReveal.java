import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;

public class oldImageReveal extends JFrame {
    private BufferedImage originalImage1, originalImage2;
    private BufferedImage displayImage1, displayImage2;
    private ImagePanel panel1, panel2;

    public oldImageReveal() {
        setTitle("Проявление изображения");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));
        setSize(800, 400);
        setLocationRelativeTo(null);

        originalImage1 = loadOrCreateImage("src/img.jpg", Color.RED);
        originalImage2 = loadOrCreateImage("src/img.jpg", Color.BLUE);

        displayImage1 = createWhiteImage(originalImage1.getWidth(), originalImage1.getHeight());
        displayImage2 = createWhiteImage(originalImage2.getWidth(), originalImage2.getHeight());

        panel1 = new ImagePanel(displayImage1);
        panel2 = new ImagePanel(displayImage2);
        add(panel1);
        add(panel2);

        startRevealEffect();
    }

    // Метод для загрузки изображения или создания тестового
    private BufferedImage loadOrCreateImage(String path, Color fallbackColor) {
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

    // Создание белого изображения
    private BufferedImage createWhiteImage(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return img;
    }

    // Панель для отображения изображения
    private static class ImagePanel extends JPanel {
        private BufferedImage image;

        public ImagePanel(BufferedImage image) {
            this.image = image;
            setPreferredSize(new Dimension(image.getWidth(), image.getHeight()));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(image, 0, 0, null);
        }

        public void setPixel(int x, int y, int color) {
            image.setRGB(x, y, color);
            repaint();
        }
    }

    // Метод для запуска потоков с эффектом проявления
    private void startRevealEffect() {
        // Поток для первого изображения
        Thread thread1 = new Thread(() -> {
            int width = originalImage1.getWidth();
            int height = originalImage1.getHeight();
            // Создаем список всех координат пикселей
            ArrayList<Point> pixels = new ArrayList<>();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels.add(new Point(x, y));
                }
            }
            Collections.shuffle(pixels); // Перемешиваем координаты

            // Обрабатываем все пиксели в случайном порядке
            for (Point p : pixels) {
                panel1.setPixel(p.x, p.y, originalImage1.getRGB(p.x, p.y));
                try {
                    Thread.sleep(0,10000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Первое изображение полностью проявлено");
        }, "RevealThread1");

        // Поток для второго изображения
        Thread thread2 = new Thread(() -> {
            int width = originalImage2.getWidth();
            int height = originalImage2.getHeight();
            // Создаем список всех координат пикселей
            ArrayList<Point> pixels = new ArrayList<>();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels.add(new Point(x, y));
                }
            }
            Collections.shuffle(pixels); // Перемешиваем координаты

            // Обрабатываем все пиксели в случайном порядке
            for (Point p : pixels) {
                panel2.setPixel(p.x, p.y, originalImage2.getRGB(p.x, p.y));
                try {
                    Thread.sleep(0,100000); // Медленнее (2 мс на пиксель)
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Второе изображение полностью проявлено");
        }, "RevealThread2");

        // Запуск потоков
        thread1.start();
        thread2.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            oldImageReveal frame = new oldImageReveal();
            frame.setVisible(true);
        });
    }
}