public class Polynomial {
    private final double[] coefficients; // порядок: от старшего коэффициента к младшему


    public Polynomial(double[] coefficients) {
        this.coefficients = coefficients;
    }


    public double evaluate(double x) {

        double result = 0.0;
        for (double coef : coefficients) {
            result = result * x + coef;
        }
        return result;
    }
}