import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import java.io.IOException;
import java.io.PrintWriter;


@WebServlet(name = "PolynomialServlet", urlPatterns = {"/polynomial"})
public class PolynomialServlet extends HttpServlet {


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect("index.jsp");
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {


        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");


        try (PrintWriter out = response.getWriter()) {
            int degree = Integer.parseInt(request.getParameter("degree"));
            double x = Double.parseDouble(request.getParameter("x"));


            double[] coefficients = new double[degree + 1];
            for (int i = 0; i <= degree; i++) {
                String param = request.getParameter("a" + i);
                if (param == null || param.trim().isEmpty()) {
                    throw new IllegalArgumentException("Коэффициент a" + i + " не задан");
                }
                coefficients[i] = Double.parseDouble(param);
            }


            Polynomial poly = new Polynomial(coefficients);
            double result = poly.evaluate(x);


            out.println("<!doctype html><html><head><meta charset=\"utf-8\"><title>Результат</title></head><body>");
            out.println("<h2>Результат вычисления полинома</h2>");
            out.println("<p>P(" + x + ") = " + result + "</p>");
            out.println("<a href=\"index.jsp\">Назад</a>");
            out.println("</body></html>");


        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ошибка ввода: " + e.getMessage());
        }
    }
}