// src/main/java/BookServlet.java
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/books")
public class BookServlet extends HttpServlet {
    private BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String q = req.getParameter("q");
            List<Book> books;

            if (q == null || q.trim().isEmpty()) {
                books = bookDAO.getAllBooks();
            } else {
                // Используем новый гибкий поиск
                books = bookDAO.searchBooks(q);
            }

            req.setAttribute("books", books);
            req.setAttribute("searchQuery", q);
            req.getRequestDispatcher("/list.jsp").forward(req, resp);

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String title = req.getParameter("title");
        String author = req.getParameter("author");

        try {
            // ВАЛИДАЦИЯ: автор должен содержать только фамилию или имя+фамилию
            String validationError = validateAuthor(author);

            if (validationError != null) {
                // Сохраняем ошибку и показываем форму снова
                req.setAttribute("error", validationError);
                req.setAttribute("title", title);
                req.setAttribute("author", author);

                List<Book> books = bookDAO.getAllBooks();
                req.setAttribute("books", books);
                req.getRequestDispatcher("/list.jsp").forward(req, resp);
                return;
            }

            bookDAO.addBook(new Book(title, author));
            resp.sendRedirect("books");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        System.out.println("🗑️ DELETE запрос получен");

        try {
            String idParam = req.getParameter("id");
            System.out.println("ID для удаления: " + idParam);

            if (idParam == null || idParam.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("ID не указан");
                return;
            }

            long id = Long.parseLong(idParam);
            boolean deleted = bookDAO.deleteBook(id);

            if (deleted) {
                System.out.println("✅ Книга ID=" + id + " удалена");
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("Книга удалена");
            } else {
                System.out.println("❌ Книга ID=" + id + " не найдена");
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("Книга не найдена");
            }

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Некорректный ID");
        } catch (SQLException e) {
            System.err.println("❌ SQL ошибка при удалении: " + e.getMessage());
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("Ошибка базы данных");
        }
    }
    /**
     * Валидация автора: разрешены только фамилия или имя+фамилия
     */
    private String validateAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            return "Автор не может быть пустым";
        }

        author = author.trim();

        // Проверка на допустимые символы
        if (!author.matches("^[А-ЯЁA-Z][а-яёa-z]+(?:\\s+[А-ЯЁA-Z][а-яёa-z]+)*$")) {
            return "Формат: Фамилия или Имя Фамилия (только буквы, каждое слово с заглавной)";
        }

        // Разбиваем на слова
        String[] words = author.split("\\s+");

        // Разрешаем: 1 слово (фамилия) или 2 слова (имя фамилия)
        if (words.length > 2) {
            return "Максимум 2 слова: Фамилия или Имя Фамилия";
        }

        // Проверяем каждое слово
        for (String word : words) {
            if (word.length() < 2) {
                return "Каждое слово должно содержать минимум 2 буквы";
            }
            if (word.length() > 50) {
                return "Слишком длинное слово (максимум 50 букв)";
            }
        }

        return null; // Валидация пройдена
    }
}