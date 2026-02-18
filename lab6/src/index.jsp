<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Polynomial Evaluator</title>
<script>
function generateCoefficientFields() {
const degreeEl = document.getElementById("degree");
let degree = parseInt(degreeEl.value);
if (isNaN(degree) || degree < 0) degree = 0;
const container = document.getElementById("coefficients");
container.innerHTML = "";
for (let i = 0; i <= degree; i++) {
container.innerHTML += `a${i}: <input name="a${i}" required pattern="[-+]?\\d*(\\\\.\\d+)?"><br>`;
}
}
</script>
</head>
<body onload="generateCoefficientFields()">
<h2>Вычисление значения полинома</h2>
<form method="post" action="lab6">
Степень полинома: <input id="degree" name="degree" type="number" value="0" min="0" required oninput="generateCoefficientFields()"><br><br>
<div id="coefficients"></div>
Значение x: <input name="x" required pattern="[-+]?\\d*(\\\\.\\d+)?"><br><br>
<button type="submit">Вычислить</button>
</form>
</body>
</html>