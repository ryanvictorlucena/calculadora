package backend;

public class Funcoes {

    public static double soma(double a, double b) {
        return a + b;
    }

    public static double subtracao(double a, double b) {
        return a - b;
    }

    public static double multiplicacao(double a, double b) {
        return a * b;
    }

    public static double divisao(double a, double b) {
        if (b == 0.0) {
            throw new IllegalArgumentException("Não é possível dividir por 0");
        }
        return a / b;
    }
}
