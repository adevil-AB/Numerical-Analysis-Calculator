package numericalcalculator.util;

public class ExpressionParser {
    private final String expression;
    private final double x;
    private int position = 0;

    public ExpressionParser(String expression, double x) {
        this.expression = expression.replaceAll("\\s+", "").toLowerCase();
        this.x = x;
    }

    public double parse() {
        double value = parseExpression();

        if (position < expression.length()) {
            throw new RuntimeException("Unexpected character: " + expression.charAt(position));
        }

        return value;
    }

    private double parseExpression() {
        double value = parseTerm();

        while (position < expression.length()) {
            char operator = expression.charAt(position);

            if (operator == '+') {
                position++;
                value += parseTerm();
            } else if (operator == '-') {
                position++;
                value -= parseTerm();
            } else {
                break;
            }
        }

        return value;
    }

    private double parseTerm() {
        double value = parsePower();

        while (position < expression.length()) {
            char operator = expression.charAt(position);

            if (operator == '*') {
                position++;
                value *= parsePower();
            } else if (operator == '/') {
                position++;
                value /= parsePower();
            } else {
                break;
            }
        }

        return value;
    }

    private double parsePower() {
        double value = parseUnary();

        if (position < expression.length() && expression.charAt(position) == '^') {
            position++;
            value = Math.pow(value, parsePower());
        }

        return value;
    }

    private double parseUnary() {
        if (position < expression.length() && expression.charAt(position) == '+') {
            position++;
            return parseUnary();
        }

        if (position < expression.length() && expression.charAt(position) == '-') {
            position++;
            return -parseUnary();
        }

        return parsePrimary();
    }

    private double parsePrimary() {
        if (position >= expression.length()) {
            throw new RuntimeException("Unexpected end of expression.");
        }

        char current = expression.charAt(position);

        if (current == '(') {
            position++;
            double value = parseExpression();

            if (position >= expression.length() || expression.charAt(position) != ')') {
                throw new RuntimeException("Missing closing parenthesis.");
            }

            position++;
            return value;
        }

        if (Character.isDigit(current) || current == '.') {
            int start = position;

            while (position < expression.length()
                    && (Character.isDigit(expression.charAt(position))
                    || expression.charAt(position) == '.')) {
                position++;
            }

            return Double.parseDouble(expression.substring(start, position));
        }

        if (Character.isLetter(current)) {
            int start = position;

            while (position < expression.length()
                    && Character.isLetterOrDigit(expression.charAt(position))) {
                position++;
            }

            String name = expression.substring(start, position);

            if (name.equals("x")) {
                return x;
            }

            if (name.equals("pi")) {
                return Math.PI;
            }

            if (name.equals("e")) {
                return Math.E;
            }

            if (position >= expression.length() || expression.charAt(position) != '(') {
                throw new RuntimeException("Function needs parentheses: " + name);
            }

            position++;
            double argument = parseExpression();

            if (position >= expression.length() || expression.charAt(position) != ')') {
                throw new RuntimeException("Missing closing parenthesis after function: " + name);
            }

            position++;
            return applyFunction(name, argument);
        }

        throw new RuntimeException("Unexpected character: " + current);
    }

    private double applyFunction(String name, double argument) {
        if (name.equals("sin")) {
            return Math.sin(argument);
        }

        if (name.equals("cos")) {
            return Math.cos(argument);
        }

        if (name.equals("tan")) {
            return Math.tan(argument);
        }

        if (name.equals("log")) {
            return Math.log(argument);
        }

        if (name.equals("log10")) {
            return Math.log10(argument);
        }

        if (name.equals("exp")) {
            return Math.exp(argument);
        }

        if (name.equals("sqrt")) {
            return Math.sqrt(argument);
        }

        if (name.equals("abs")) {
            return Math.abs(argument);
        }

        throw new RuntimeException("Unknown function: " + name);
    }
}