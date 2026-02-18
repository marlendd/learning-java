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
    if (degree > 100) {
        degree = 100;
        degreeEl.value = 100;
        alert("Максимальная степень полинома: 100");
    }

    const container = document.getElementById("coefficients");
    container.innerHTML = "";

    for (let i = 0; i <= degree; i++) {
        container.innerHTML +=
            'a<sub>' + i + '</sub>: ' +
            '<input type="text" name="a' + i + '" required placeholder="0.0" pattern="-?\\d+(\\.\\d+)?">' +
            '<br>';
    }
}
</script>
</head>
<body onload="generateCoefficientFields()">
<h2>Вычисление значения полинома</h2>
<form method="post" action="polynomial" onsubmit="return validateForm()">
    Степень полинома:
    <input id="degree" name="degree" type="number" value="2" min="0" max="100"
           oninput="generateCoefficientFields()" required><br><br>

    <div id="coefficients"></div>

    Значение x: <input name="x" required pattern="-?\\d+(\\.\\d+)?" placeholder="0.0"><br><br>
    <button type="submit">Вычислить</button>
</form>

<script>
function validateForm() {
    const degree = parseInt(document.getElementById("degree").value);

    if (degree < 0 || degree > 100) {
        alert("Степень полинома должна быть от 0 до 100");
        return false;
    }

    for (let i = 0; i <= degree; i++) {
        const coeffInput = document.querySelector('input[name="a' + i + '"]');
        if (coeffInput && !isValidNumber(coeffInput.value)) {
            alert("Коэффициент a" + i + " должен быть числом");
            coeffInput.focus();
            return false;
        }
    }

    const xInput = document.querySelector('input[name="x"]');
    if (!isValidNumber(xInput.value)) {
        alert("Значение x должно быть числом");
        xInput.focus();
        return false;
    }

    return true;
}

function isValidNumber(value) {
    return /^-?\d+(\.\d+)?$/.test(value.trim());
}
</script>
</body>
</html>