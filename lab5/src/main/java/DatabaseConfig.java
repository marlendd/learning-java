import java.sql.*;

public class DatabaseConfig {

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL Driver успешно зарегистрирован");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL Driver не найден!");
            throw new RuntimeException("MySQL Driver не найден", e);
        }
    }

    private static final String URL =
            "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";

    private static final String USER = "root";
    private static final String PASS = "g2lit7or";

    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("✅ Подключение к БД установлено");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ Ошибка подключения к БД: " + e.getMessage());
            throw e;
        }
    }


    public static void initDatabase() {
        System.out.println("🔄 Инициализация базы данных...");

        String rootUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";

        String createDB = "CREATE DATABASE IF NOT EXISTS library_db " +
                "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";

        String createTable = """
            CREATE TABLE IF NOT EXISTS library_db.books (
                id INT AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(255) NOT NULL,
                author VARCHAR(255) NOT NULL,
                INDEX idx_title (title),
                INDEX idx_author (author)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """;

        try (Connection conn = DriverManager.getConnection(rootUrl, USER, PASS);
             Statement stmt = conn.createStatement()) {

            // Создаем базу данных
            stmt.executeUpdate(createDB);
            System.out.println("✅ База данных проверена/создана");

            // Используем базу данных
            stmt.executeUpdate("USE library_db");

            // Создаем таблицу
            stmt.executeUpdate(createTable);
            System.out.println("✅ Таблица books проверена/создана");

            // Проверяем есть ли данные
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM books");
            if (rs.next() && rs.getInt(1) == 0) {
                addSampleBooks(stmt);
            }

        } catch (SQLException e) {
            System.err.println("❌ Ошибка при инициализации базы данных:");
            e.printStackTrace();
        }
    }


    private static void addSampleBooks(Statement stmt) throws SQLException {
        String[] books = {
                "('Война и мир', 'Лев Толстой')",
                "('Преступление и наказание', 'Федор Достоевский')",
                "('Мастер и Маргарита', 'Михаил Булгаков')",
                "('Евгений Онегин', 'Александр Пушкин')",
                "('Отцы и дети', 'Иван Тургенев')",
                "('Тихий Дон', 'Михаил Шолохов')",
                "('Анна Каренина', 'Лев Толстой')",
                "('Мертвые души', 'Николай Гоголь')",
                "('Братья Карамазовы', 'Федор Достоевский')",
                "('Герой нашего времени', 'Михаил Лермонтов')"
        };

        for (String book : books) {
            stmt.executeUpdate("INSERT INTO books (title, author) VALUES " + book);
        }
        System.out.println("✅ Добавлено 10 тестовых книг");
    }

    public static void testConnection() {
        System.out.println("🔍 Тестирование подключения к БД...");
        try (Connection conn = getConnection()) {
            System.out.println("✅ Подключение к БД успешно!");

            // Проверяем версию MySQL
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT VERSION()")) {
                if (rs.next()) {
                    System.out.println("📊 Версия MySQL: " + rs.getString(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Ошибка подключения к БД: " + e.getMessage());
        }
    }
}