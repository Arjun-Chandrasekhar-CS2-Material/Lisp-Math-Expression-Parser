package lisp;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LispMathParserHiddenTest {
    private static final double EPS = 1e-9;
    private LispMathParser parser;

    @BeforeEach
    void setUp() {
        parser = new LispMathParser();
    }

    private void assertEvalEquals(double expected, String expr, String category) {
        try {
            double actual = parser.evaluate(expr);
            assertEquals(
                    expected,
                    actual,
                    EPS,
                    () -> String.format(
                            "[%s] expr='%s' -> expected %.6f, got %.6f",
                            category, expr, expected, actual));
        } catch (RuntimeException ex) {
            fail(
                    String.format(
                            "[%s] expr='%s' -> unexpected %s: %s",
                            category, expr, ex.getClass().getSimpleName(), ex.getMessage()),
                    ex);
        }
    }

    private void assertEvalThrows(Class<? extends Throwable> expectedType, String expr, String category) {
        Throwable thrown = assertThrows(
                expectedType,
                () -> {
                    double result = parser.evaluate(expr);
                    fail(String.format(
                            "[%s] expr='%s' -> expected %s, but returned %.6f",
                            category, expr, expectedType.getSimpleName(), result));
                },
                () -> String.format(
                        "[%s] expr='%s' -> did not throw %s",
                        category, expr, expectedType.getSimpleName()));
        assertNotNull(thrown);
    }

    @Test
    void testEmptyBlankNullAndUnitParens() {
        assertEvalThrows(IllegalArgumentException.class, null, "NULL_INPUT");
        assertEvalThrows(IllegalArgumentException.class, "", "EMPTY_STRING");
        assertEvalThrows(IllegalArgumentException.class, "   ", "BLANK_SPACES");
        assertEvalThrows(IllegalArgumentException.class, "()", "EMPTY_PARENS");
        assertEvalThrows(IllegalArgumentException.class, "(   )", "SPACE_ONLY_PARENS");
    }

    @Test
    void testInvalidCharactersAndTokens() {
        assertEvalThrows(IllegalArgumentException.class, "(+ a 2)", "INVALID_ALPHA_TOKEN");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 $)", "INVALID_SYMBOL_DOLLAR");
        assertEvalThrows(IllegalArgumentException.class, "(% 4 2)", "UNSUPPORTED_OPERATOR_MOD");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1.5 2)", "DECIMAL_POINT_REJECTED");
        assertEvalThrows(IllegalArgumentException.class, "foo", "BARE_INVALID_TOKEN");
    }

    @Test
    void testUnbalancedParenthesesAndArity() {
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 2", "MISSING_CLOSE_PAREN");
        assertEvalThrows(IllegalArgumentException.class, "+ 1 2)", "MISSING_OPEN_PAREN");
        assertEvalThrows(IllegalArgumentException.class, "((+ 1 2)", "EXTRA_OPEN_PAREN");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 2))", "EXTRA_CLOSE_PAREN");
        assertEvalThrows(IllegalArgumentException.class, "(+)", "ARITY_ZERO_ADD");
        assertEvalThrows(IllegalArgumentException.class, "(-)", "ARITY_ZERO_SUB");
        assertEvalThrows(IllegalArgumentException.class, "(*)", "ARITY_ZERO_MUL");
        assertEvalThrows(IllegalArgumentException.class, "(/)", "ARITY_ZERO_DIV");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1)", "ARITY_ONE_ADD");
        assertEvalThrows(IllegalArgumentException.class, "(- 5)", "ARITY_ONE_SUB");
        assertEvalThrows(IllegalArgumentException.class, "(* 2)", "ARITY_ONE_MUL");
        assertEvalThrows(IllegalArgumentException.class, "(/ 9)", "ARITY_ONE_DIV");
        assertEvalThrows(IllegalArgumentException.class, "(5 5)", "NO_OPERATOR_MULTI_NUM");
    }

    @Test
    void testMalformedStructureAndTrailingTokens() {
        assertEvalThrows(IllegalArgumentException.class, "(1 + 2)", "INFIX_ORDER");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 2) (+ 3 4)", "MULTIPLE_ROOT_EXPRS");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 2) 5", "TRAILING_NUMBER_AFTER_CLOSE");
        assertEvalThrows(IllegalArgumentException.class, "(+ 1 2)x", "TRAILING_CHAR_NO_SPACE");
    }

    @Test
    void testOuterWhitespaceAndNegativeNumbers() {
        assertEvalEquals(7.0, "  (+ 3 4)  ", "OUTER_SPACE_PADDING_ADD");
        assertEvalEquals(-15.0, "  (- -10 5)  ", "OUTER_SPACE_NEG_SUB");
        assertEvalEquals(15.0, "(- 10 -5)", "SUB_MINUS_NEGATIVE");
        assertEvalEquals(-5.0, "(- -10 -5)", "NEG_SUB_NEGATIVE");
        assertEvalEquals(-6.0, "(+ -1 -2 -3)", "VARIADIC_NEGATIVE_ADD");
        assertEvalEquals(-100.0, "  (-100)  ", "OUTER_SPACE_SINGLE_NEG");
    }

    @Test
    void testMultiDigitAndNonCommutativeChains() {
        assertEvalEquals(12345.0, "(+ 10000 2000 300 40 5)", "MULTIDIGIT_ADD");
        assertEvalEquals(9876.0, "(- 10000 100 20 4)", "MULTIDIGIT_SUB");
        assertEvalEquals(65.0, "(- 100 20 10 5)", "NONCOMM_4OP_SUB");
        assertEvalEquals(5.0, "(/ 120 2 3 4)", "NONCOMM_4OP_DIV");
        assertEvalEquals(-1.5, "(/ (- 100 40 30) 4 5)", "COMPOSED_SUB_DIV_CHAIN");
    }

    @Test
    void testDivisionByZeroDirectAndNested() {
        assertEvalThrows(ArithmeticException.class, "(/ 5 0)", "DIRECT_DIV_ZERO");
        assertEvalThrows(ArithmeticException.class, "(/ 10 2 0)", "VARIADIC_DIV_ZERO");
        assertEvalThrows(ArithmeticException.class, "(/ 10 (- 5 5))", "NESTED_DIV_ZERO_SUB");
        assertEvalThrows(ArithmeticException.class, "(+ 1 (/ 4 (- 2 2)))", "NESTED_DIV_ZERO_IN_ADD");
        assertEvalThrows(
                ArithmeticException.class,
                "(* (+ 2 3) (/ 10 (- 100 50 50)))",
                "NESTED_DIV_ZERO_IN_MUL_VARIADIC");
    }
}
