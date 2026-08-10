package numericalcalculator.methods;

import numericalcalculator.util.ExpressionParser;

public class RootMethods {

    private static double f(String expression, double x) {
        return new ExpressionParser(expression, x).parse();
    }

    private static double derivative(String expression, double x) {
        double h = 1e-6 * (Math.abs(x) + 1.0);
        return (f(expression, x + h) - f(expression, x - h)) / (2.0 * h);
    }

    public static String bisection(String expression, double a, double b, double tolerance, int maxIteration) {
        StringBuilder sb = new StringBuilder();

        sb.append("BISECTION METHOD\n");
        sb.append(String.format("%-5s %-14s %-14s %-14s %-14s %-14s%n",
                "i", "a", "b", "c", "f(c)", "error"));

        double fa = f(expression, a);
        double fb = f(expression, b);

        if (fa * fb > 0) {
            return "Bisection method requires f(a) and f(b) to have opposite signs.";
        }

        double c = a;
        double previousC;
        double error = Double.MAX_VALUE;

        for (int i = 1; i <= maxIteration; i++) {
            previousC = c;
            c = (a + b) / 2.0;

            double fc = f(expression, c);

            if (i == 1) {
                error = Math.abs(b - a) / 2.0;
            } else {
                error = Math.abs(c - previousC);
            }

            sb.append(String.format("%-5d %-14.8f %-14.8f %-14.8f %-14.8f %-14.8f%n",
                    i, a, b, c, fc, error));

            if (Math.abs(fc) < tolerance || error < tolerance) {
                break;
            }

            if (fa * fc < 0) {
                b = c;
                fb = fc;
            } else {
                a = c;
                fa = fc;
            }
        }

        sb.append("\nFinal root = ").append(String.format("%.10f", c));
        sb.append("\nFinal error = ").append(String.format("%.10f", error));

        return sb.toString();
    }

    public static String falsePosition(String expression, double a, double b, double tolerance, int maxIteration) {
        StringBuilder sb = new StringBuilder();

        sb.append("FALSE POSITION METHOD\n");
        sb.append(String.format("%-5s %-14s %-14s %-14s %-14s %-14s%n",
                "i", "a", "b", "c", "f(c)", "error"));

        double fa = f(expression, a);
        double fb = f(expression, b);

        if (fa * fb > 0) {
            return "False Position method requires f(a) and f(b) to have opposite signs.";
        }

        double c = a;
        double previousC;
        double error = Double.MAX_VALUE;

        for (int i = 1; i <= maxIteration; i++) {
            previousC = c;

            c = (a * fb - b * fa) / (fb - fa);
            double fc = f(expression, c);

            if (i == 1) {
                error = Math.abs(c);
            } else {
                error = Math.abs(c - previousC);
            }

            sb.append(String.format("%-5d %-14.8f %-14.8f %-14.8f %-14.8f %-14.8f%n",
                    i, a, b, c, fc, error));

            if (Math.abs(fc) < tolerance || error < tolerance) {
                break;
            }

            if (fa * fc < 0) {
                b = c;
                fb = fc;
            } else {
                a = c;
                fa = fc;
            }
        }

        sb.append("\nFinal root = ").append(String.format("%.10f", c));
        sb.append("\nFinal error = ").append(String.format("%.10f", error));

        return sb.toString();
    }

    public static String newtonRaphson(String expression, double x0, double tolerance, int maxIteration) {
        StringBuilder sb = new StringBuilder();

        sb.append("NEWTON-RAPHSON METHOD\n");
        sb.append(String.format("%-5s %-14s %-14s %-14s %-14s %-14s%n",
                "i", "x", "f(x)", "f'(x)", "x_new", "error"));

        double x = x0;
        double error = Double.MAX_VALUE;

        for (int i = 1; i <= maxIteration; i++) {
            double fx = f(expression, x);
            double dfx = derivative(expression, x);

            if (Math.abs(dfx) < 1e-12) {
                sb.append("\nDerivative is almost zero. Method stopped.");
                return sb.toString();
            }

            double xNew = x - fx / dfx;
            error = Math.abs(xNew - x);

            sb.append(String.format("%-5d %-14.8f %-14.8f %-14.8f %-14.8f %-14.8f%n",
                    i, x, fx, dfx, xNew, error));

            x = xNew;

            if (Math.abs(f(expression, x)) < tolerance || error < tolerance) {
                break;
            }
        }

        sb.append("\nFinal root = ").append(String.format("%.10f", x));
        sb.append("\nFinal error = ").append(String.format("%.10f", error));

        return sb.toString();
    }

    public static String secant(String expression, double x0, double x1, double tolerance, int maxIteration) {
        StringBuilder sb = new StringBuilder();

        sb.append("SECANT METHOD\n");
        sb.append(String.format("%-5s %-14s %-14s %-14s %-14s%n",
                "i", "x0", "x1", "x_new", "error"));

        double error = Double.MAX_VALUE;

        for (int i = 1; i <= maxIteration; i++) {
            double f0 = f(expression, x0);
            double f1 = f(expression, x1);

            if (Math.abs(f1 - f0) < 1e-12) {
                sb.append("\nDivision by almost zero. Method stopped.");
                return sb.toString();
            }

            double xNew = x1 - f1 * (x1 - x0) / (f1 - f0);
            error = Math.abs(xNew - x1);

            sb.append(String.format("%-5d %-14.8f %-14.8f %-14.8f %-14.8f%n",
                    i, x0, x1, xNew, error));

            x0 = x1;
            x1 = xNew;

            if (Math.abs(f(expression, x1)) < tolerance || error < tolerance) {
                break;
            }
        }

        sb.append("\nFinal root = ").append(String.format("%.10f", x1));
        sb.append("\nFinal error = ").append(String.format("%.10f", error));

        return sb.toString();
    }

    public static String fixedPointIteration(String gExpression, double x0, double tolerance, int maxIteration) {
        StringBuilder sb = new StringBuilder();

        sb.append("FIXED POINT ITERATION\n");
        sb.append(String.format("%-5s %-14s %-14s %-14s%n",
                "i", "x", "g(x)", "error"));

        double x = x0;
        double error = Double.MAX_VALUE;

        for (int i = 1; i <= maxIteration; i++) {
            double xNew = f(gExpression, x);
            error = Math.abs(xNew - x);

            sb.append(String.format("%-5d %-14.8f %-14.8f %-14.8f%n",
                    i, x, xNew, error));

            x = xNew;

            if (error < tolerance) {
                break;
            }
        }

        sb.append("\nFinal fixed point/root = ").append(String.format("%.10f", x));
        sb.append("\nFinal error = ").append(String.format("%.10f", error));

        return sb.toString();
    }
}