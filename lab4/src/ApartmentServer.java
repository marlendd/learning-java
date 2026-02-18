import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.*;

public class ApartmentServer {
    private static final int PORT = 12345;
    private static final String LOG_FILE = "server.log";
    private static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long INACTIVITY_TIMEOUT_MS = 3 * 60 * 1000;

    private static final ScheduledExecutorService timeoutScheduler =
            Executors.newScheduledThreadPool(1);

    private static ApartmentDatabase db = new ApartmentDatabase();

    public static void main(String[] args) {
        log("Сервер поиска квартир запущен на порту " + PORT + "...");
        log("Таймаут бездействия: " + (INACTIVITY_TIMEOUT_MS / 1000) + " сек.");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClientWithTimeout(clientSocket)).start();
            }
        } catch (IOException e) {
            log("ОШИБКА сервера: " + e.getMessage());
            e.printStackTrace();
        } finally {
            timeoutScheduler.shutdown();
        }
    }

    private static void handleClientWithTimeout(Socket socket) {
        String clientIP = socket.getInetAddress().getHostAddress();
        int clientPort = socket.getPort();
        String clientId = clientIP + ":" + clientPort;

        log("Подключился клиент: " + clientId);

        ScheduledFuture<?> timeoutTask = null;
        ObjectInputStream in = null;

        try {
            socket.setSoTimeout((int) INACTIVITY_TIMEOUT_MS);

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            double maxPrice = (Double) in.readObject();
            String priceStr = String.format("%,.0f", maxPrice);
            priceStr = priceStr.replace('\u00A0', ' ');
            log("Запрос от " + clientId + ": найти квартиры до " + priceStr + " руб.");

            // Поиск и отправка
            List<Apartment> result = db.findByMaxPrice(maxPrice);
            out.writeObject(result);
            out.flush();
            log("Ответ " + clientId + ": отправлено " + result.size() + " квартир(ы).");


            while (true) {
                try {
                    socket.setSoTimeout((int) INACTIVITY_TIMEOUT_MS);
                    maxPrice = (Double) in.readObject();
                    log("Новый запрос от " + clientId + ": до " + String.format("%,.0f", maxPrice) + " руб.");

                    result = db.findByMaxPrice(maxPrice);
                    out.writeObject(result);
                    out.flush();
                    log("Ответ " + clientId + ": отправлено " + result.size() + " квартир(ы).");

                } catch (SocketTimeoutException e) {
                    log("ТАЙМАУТ: клиент " + clientId + " бездействовал > 3 мин. Разрыв.");
                    break;
                }
            }

        } catch (SocketTimeoutException e) {
            log("ТАЙМАУТ при первом подключении: " + clientId + " не прислал запрос за 3 мин.");
        } catch (EOFException e) {
            log("Клиент " + clientId + " отключился неожиданно.");
        } catch (Exception e) {
            log("ОШИБКА при обработке клиента " + clientId + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (timeoutTask != null) timeoutTask.cancel(true);
            closeSocket(socket, clientId);

        }
    }

    private static void closeSocket(Socket socket, String clientId) {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                log("Отключился клиент: " + clientId);
            }
        } catch (IOException e) {
            log("Ошибка при закрытии сокета: " + e.getMessage());
        }
    }

    private static synchronized void log(String message) {
        String timestamp = LocalDateTime.now().format(DTF);
        String logEntry = timestamp + " | " + message;
        System.out.println(logEntry);

        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(logEntry);
        } catch (IOException e) {
            System.err.println("Ошибка записи в лог: " + e.getMessage());
        }
    }
}