<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Polynomial Result</title>
</head>
<body>
<h2>Результат вычисления полинома</h2>

<p><strong>Степень полинома:</strong> ${degree}</p>

<p><strong>Коэффициенты:</strong><br>
<%
    double[] coefficients = (double[]) request.getAttribute("coefficients");
    for (int i = 0; i < coefficients.length; i++) {
        out.print("a" + i + " = " + coefficients[i] + "<br>");
    }
%>
</p>

<p><strong>Точка x:</strong> ${x}</p>

<p><strong>Значение полинома P(${x}):</strong> ${result}</p>

<br>
<a href="index.jsp">Вычислить снова</a>
</body>
</html>