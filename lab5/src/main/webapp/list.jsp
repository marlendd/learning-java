<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Библиотека</title>
    <style>
        /* ... существующие стили ... */
        .search-hint {
            color: #666;
            font-size: 14px;
            margin-top: 5px;
        }
        .validation-error {
            color: #d32f2f;
            background-color: #ffebee;
            padding: 10px;
            border-radius: 4px;
            margin: 10px 0;
            border-left: 4px solid #d32f2f;
        }
        .search-results {
            color: #1976d2;
            margin: 10px 0;
        }
    </style>
    <script>
        function deleteBook(id) {
            if (!confirm('Удалить эту книгу?')) return;

            fetch('books?id=' + id, {method: 'DELETE'})
            .then(response => {
                if (response.ok) {
                    document.getElementById('row-' + id).remove();
                    updateCount();
                }
            });
        }

        function updateCount() {
            const rows = document.querySelectorAll('table tr').length - 1;
            document.querySelector('h2').innerHTML =
                'Все книги <span class="counter">(' + Math.max(0, rows) + ')</span>';
        }

        // Валидация автора перед отправкой
        function validateAuthor() {
            const authorInput = document.getElementById('authorInput');
            const author = authorInput.value.trim();
            const words = author.split(/\s+/).filter(w => w.length > 0);

            // Разрешаем 1 слово (фамилия) или 2 слова (имя фамилия)
            if (words.length === 0) {
                return 'Введите автора';
            }
            if (words.length > 2) {
                return 'Максимум 2 слова: Фамилия или Имя Фамилия';
            }

            // Проверяем формат каждого слова
            for (let word of words) {
                if (!/^[А-ЯЁA-Z]/.test(word)) {
                    return 'Каждое слово должно начинаться с заглавной буквы';
                }
            }

            return null; // Валидация пройдена
        }

        function validateForm(event) {
            const error = validateAuthor();
            const errorDiv = document.getElementById('authorError');

            if (error) {
                errorDiv.textContent = error;
                errorDiv.style.display = 'block';
                event.preventDefault();
                return false;
            }

            return true;
        }
    </script>
</head>
<body>
    <h1>📚 Библиотека</h1>

    <!-- Сообщения об ошибках валидации -->
    <c:if test="${not empty error}">
        <div class="validation-error">
            <strong>Ошибка:</strong> ${error}
        </div>
    </c:if>

    <!-- Форма добавления книги -->
    <form action="books" method="post" onsubmit="return validateForm(event)">
        <div>
            <label>Название книги:</label><br>
            <input type="text" name="title" required
                   value="${title}"
                   style="width: 300px;">
        </div>

        <div style="margin-top: 15px;">
            <label>Автор:</label><br>
            <input type="text" name="author" id="authorInput" required
                   value="${author}"
                   placeholder="Фамилия или Имя Фамилия"
                   style="width: 300px;">
            <div id="authorError" class="error-message" style="display: none;"></div>
            <div class="search-hint">
                Формат: "Толстой" или "Лев Толстой"
            </div>
        </div>

        <button type="submit" style="margin-top: 15px;">➕ Добавить книгу</button>
    </form>

    <hr>

    <!-- Форма поиска -->
    <div style="background: #f5f5f5; padding: 15px; border-radius: 5px;">
        <form action="books" method="get">
            <label><strong>🔍 Поиск автора:</strong></label><br>
            <input type="text" name="q"
                   value="${param.q}"
                   placeholder="Введите фамилию, имя или имя фамилию..."
                   style="width: 400px; padding: 8px;">
            <button type="submit">Найти</button>

            <div class="search-hint">
                Примеры поиска: "толстой" | "лев" | "лев толстой"
            </div>

            <c:if test="${not empty param.q}">
                <div class="search-results">
                    <strong>Результаты поиска для:</strong> "${param.q}"
                </div>
            </c:if>
        </form>
    </div>

    <h2>Все книги <span class="counter">(${books.size()})</span></h2>

    <c:choose>
        <c:when test="${empty books}">
            <div style="text-align: center; padding: 40px; color: #666;">
                <c:choose>
                    <c:when test="${not empty param.q}">
                        📭 По запросу "${param.q}" ничего не найдено
                    </c:when>
                    <c:otherwise>
                        📚 Библиотека пуста. Добавьте первую книгу!
                    </c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <c:otherwise>
            <table>
                <tr>
                    <th>ID</th>
                    <th>Название</th>
                    <th>Автор</th>
                    <th>Действие</th>
                </tr>
                <c:forEach items="${books}" var="book">
                    <tr id="row-${book.id}">
                        <td>${book.id}</td>
                        <td>${book.title}</td>
                        <td>${book.author}</td>
                        <td>
                            <button class="delete-btn" onclick="deleteBook(${book.id})">
                                Удалить
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</body>
</html>