// src/main/java/BookDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BookDAO {

    public void addBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    book.setId(rs.getLong(1));
                }
            }
        }
    }

    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(new Book(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("author")
                ));
            }
        }
        return books;
    }

    /**
     * Простой поиск - ищет все слова запроса в любом месте имени автора
     */
    public List<Book> searchBooks(String query) throws SQLException {
        List<Book> books = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            return getAllBooks();
        }

        // Приводим к нижнему регистру
        String search = query.trim().toLowerCase();

        // Разбиваем на слова
        String[] words = search.split("\\s+");

        // Собираем условия поиска
        StringBuilder sql = new StringBuilder("SELECT * FROM books WHERE ");
        List<String> conditions = new ArrayList<>();

        for (String word : words) {
            conditions.add("LOWER(author) LIKE ?");
        }

        sql.append(String.join(" AND ", conditions));
        sql.append(" ORDER BY author");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            // Устанавливаем параметры
            for (int i = 0; i < words.length; i++) {
                ps.setString(i + 1, "%" + words[i] + "%");
            }

            // Отладка
            System.out.println("🔍 SQL: " + sql);
            System.out.println("🔍 Параметры: " + Arrays.toString(words));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("author")
                    );
                    books.add(book);
                    System.out.println("📖 Найдена: " + book.getAuthor());
                }
            }
        }

        return books;
    }

    public boolean deleteBook(long id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public Book getBookById(long id) throws SQLException {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("author")
                    );
                }
            }
        }
        return null; // Книга не найдена
    }

    public boolean isEmpty() throws SQLException {
        String sql = "SELECT COUNT(*) FROM books";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    public void addSampleBooks() throws SQLException {
        String[][] data = {
                {"Война и мир", "Лев Толстой"},
                {"1984", "Джордж Оруэлл"},
                {"Мастер и Маргарита", "Михаил Булгаков"},
                {"Гарри Поттер", "Дж. К. Роулинг"},
                {"Дюна", "Фрэнк Герберт"}
        };
        for (String[] row : data) {
            addBook(new Book(row[0], row[1]));
        }
        System.out.println("Добавлено 5 книг.");
    }
}