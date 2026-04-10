public final class ExpressionEvaluator {
    private ExpressionEvaluator() {
    }

    public static double evaluate(String expression) {
        Parser parser = new Parser(expression);
        double result = parser.parse();
        if (!parser.isAtEnd()) {
            throw new IllegalArgumentException("Expressao invalida.");
        }
        return result;
    }

    public static String formatResult(double value) {
        if (Math.rint(value) == value) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    private static final class Parser {
        private final String input;
        private int position;

        private Parser(String input) {
            this.input = input;
        }

        private double parse() {
            double value = parseExpression();
            skipWhitespace();
            return value;
        }

        private boolean isAtEnd() {
            skipWhitespace();
            return position >= input.length();
        }

        private double parseExpression() {
            double value = parseTerm();

            while (true) {
                skipWhitespace();
                if (match('+')) {
                    value += parseTerm();
                } else if (match('-')) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parsePower();

            while (true) {
                skipWhitespace();
                if (peek("**")) {
                    return value;
                }
                if (match('*')) {
                    value *= parsePower();
                } else if (match('/')) {
                    if (match('/')) {
                        double divisor = parsePower();
                        ensureNotZero(divisor);
                        value = Math.floor(value / divisor);
                    } else {
                        double divisor = parsePower();
                        ensureNotZero(divisor);
                        value /= divisor;
                    }
                } else if (match('%')) {
                    double divisor = parsePower();
                    ensureNotZero(divisor);
                    value %= divisor;
                } else {
                    return value;
                }
            }
        }

        private double parsePower() {
            double value = parseUnary();
            skipWhitespace();

            if (match("**")) {
                double exponent = parsePower();
                return Math.pow(value, exponent);
            }

            if (match('^')) {
                double exponent = parsePower();
                return Math.pow(value, exponent);
            }

            return value;
        }

        private double parseUnary() {
            skipWhitespace();
            if (match('+')) {
                return parseUnary();
            }
            if (match('-')) {
                return -parseUnary();
            }
            return parsePrimary();
        }

        private double parsePrimary() {
            skipWhitespace();
            if (match('(')) {
                double value = parseExpression();
                skipWhitespace();
                if (!match(')')) {
                    throw new IllegalArgumentException("Parenteses nao fechados.");
                }
                return value;
            }
            return parseNumber();
        }

        private double parseNumber() {
            skipWhitespace();
            int start = position;

            while (position < input.length()) {
                char current = input.charAt(position);
                if (Character.isDigit(current) || current == '.') {
                    position++;
                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException("Apenas numeros e operacoes matematicas simples sao permitidos.");
            }

            try {
                return Double.parseDouble(input.substring(start, position));
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException("Expressao invalida.", error);
            }
        }

        private void ensureNotZero(double divisor) {
            if (divisor == 0.0d) {
                throw new IllegalArgumentException("Divisao por zero nao permitida.");
            }
        }

        private void skipWhitespace() {
            while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
                position++;
            }
        }

        private boolean match(char expected) {
            if (position < input.length() && input.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private boolean match(String expected) {
            if (peek(expected)) {
                position += expected.length();
                return true;
            }
            return false;
        }

        private boolean peek(String expected) {
            return input.regionMatches(position, expected, 0, expected.length());
        }
    }
}
