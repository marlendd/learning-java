import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;

@WebServlet("/polynomial")
public class PolynomialServlet extends HttpServlet {

    private static final int MAX_DEGREE = 100;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // получаем и валидируем степень
            String degreeStr = request.getParameter("degree");
            if (degreeStr == null || degreeStr.trim().isEmpty()) {
                showError(out, "Степень полинома не указана");
                return;
            }

            int degree = Integer.parseInt(degreeStr);

            if (degree < 0 || degree > MAX_DEGREE) {
                showError(out, "Степень полинома должна быть от 0 до " + MAX_DEGREE);
                return;
            }

            // x
            String xStr = request.getParameter("x");
            if (xStr == null || xStr.trim().isEmpty()) {
                showError(out, "Значение x не указано");
                return;
            }
            double x = Double.parseDouble(xStr);

            // сборка кф
            double[] coefficients = new double[degree + 1];
            for (int i = 0; i <= degree; i++) {
                String coeffStr = request.getParameter("a" + i);
                if (coeffStr == null || coeffStr.trim().isEmpty()) {
                    showError(out, "Коэффициент a" + i + " не указан");
                    return;
                }
                coefficients[i] = Double.parseDouble(coeffStr);
            }

            Polynomial poly = new Polynomial(coefficients);
            double result = poly.evaluate(x);

            out.println("<html><head><title>Результат</title></head><body>");
            out.println("<h2>Результат вычисления полинома</h2>");
            out.println("<p><b>Степень полинома:</b> " + degree + "</p>");

            out.println("<p><b>Коэффициенты:</b><br>");
            for (int i = 0; i <= degree; i++) {
                out.println("a<sub>" + i + "</sub> = " + coefficients[i] + "<br>");
            }
            out.println("</p>");

            out.println("<p><b>Значение x:</b> " + x + "</p>");
            out.println("<h3>P(" + x + ") = " + result + "</h3>");

            // формула полинома
            out.println("<p><b>Полином:</b> P(x) = ");
            for (int i = 0; i <= degree; i++) {
                if (coefficients[i] != 0) {
                    if (i > 0 && coefficients[i] > 0) out.print(" + ");
                    if (coefficients[i] < 0) out.print(" - ");
                    out.print(Math.abs(coefficients[i]));
                    if (i > 0) out.print("x");
                    if (i > 1) out.print("<sup>" + i + "</sup>");
                }
            }
            out.println("</p>");

            out.println("<br><a href='index.jsp'>Вычислить снова</a>");
            out.println("</body></html>");

        } catch (NumberFormatException e) {
            showError(out, "Ошибка формата чисел! Вводите числа в правильном формате (например: 3.14, -2, 5)");
        } catch (Exception e) {
            showError(out, "Произошла ошибка: " + e.getMessage());
        }
    }

    private void showError(PrintWriter out, String message) {
        out.println("<html><head><title>Ошибка</title></head><body>");
        out.println("<div style='color: red; border: 2px solid red; padding: 10px; margin: 20px;'>");
        out.println("<h2>❌ Ошибка ввода</h2>");
        out.println("<p>" + message + "</p>");
        out.println("</div>");
        out.println("<a href='index.jsp'>Вернуться к форме</a>");
        out.println("</body></html>");
    }
}