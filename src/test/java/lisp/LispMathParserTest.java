package lisp;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LispMathParserTest {
    private LispMathParser parser;

    @BeforeEach
    void setUp() {
        parser = new LispMathParser();
    }

    @Test
    void testBasicAddition() {
        assertEquals(6.0, parser.evaluate("(+ 1 2 3)"));
        assertEquals(15.0, parser.evaluate("(+ 5 5 5)"));
        assertEquals(0.0, parser.evaluate("(+ -1 1 0)"));
    }

    @Test
    void testBasicSubtraction() {
        assertEquals(3.0, parser.evaluate("(- 10 5 2)"));
        assertEquals(-5.0, parser.evaluate("(- 0 5)"));
        assertEquals(10.0, parser.evaluate("(- 20 10)"));
    }

    @Test
    void testBasicMultiplication() {
        assertEquals(24.0, parser.evaluate("(* 2 3 4)"));
        assertEquals(0.0, parser.evaluate("(* 10 0 5)"));
        assertEquals(-30.0, parser.evaluate("(* -5 2 3)"));
    }

    @Test
    void testBasicDivision() {
        assertEquals(2.0, parser.evaluate("(/ 20 2 5)"));
        assertEquals(1.0, parser.evaluate("(/ 5 5)"));
        assertEquals(0.5, parser.evaluate("(/ 1 2)"));
    }

    @Test
    void testDivisionByZero() {
        assertThrows(ArithmeticException.class, () -> parser.evaluate("(/ 5 0)"));
        assertThrows(ArithmeticException.class, () -> parser.evaluate("(/ 10 2 0)"));
    }

    @Test
    void testNestedExpressions() {
        assertEquals(12.0, parser.evaluate("(+ (* 2 3) (- 10 4))"));
        assertEquals(8.0, parser.evaluate("(+ 2 (* 2 3))"));
        assertEquals(16.0, parser.evaluate("(+ (* 2 (+ 1 2)) (- 20 10))"));
    }

    @Test
    void testDeeplyNestedExpressions() {
        assertEquals(24.0, parser.evaluate("(+ (* 2 (+ 3 (* 2 2))) (- (* 5 4) 10))"));
        assertEquals(110.0, parser.evaluate("(+ (* 2 (* 3 (+ 4 6))) (/ 100 2))"));
        assertEquals(280.0, parser.evaluate("(* (+ 2 3) (- 10 2) (/ 84 12))"));
    }

    @Test
    void testSingleNumberExpression() {
        assertEquals(5.0, parser.evaluate("(5)"));
        assertEquals(-10.0, parser.evaluate("(-10)"));
        assertEquals(0.0, parser.evaluate("(0)"));
    }

    @Test
    void testMalformedExpressions() {
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(+ 1 2"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("+ 1 2)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(+)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(5 5)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(+ 1)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(- 5)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(* 10)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(/ 20)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(/)"));
        assertThrows(IllegalArgumentException.class, () -> parser.evaluate("(+)"));
    }

    @Test
    void testWhitespaceHandling() {
        assertEquals(6.0, parser.evaluate("( + 1 2 3 )"));
        assertEquals(10.0, parser.evaluate("( +   5   5 )"));
        assertEquals(7.0, parser.evaluate("( + 3  4 )"));
    }

    @Test
    void testNegativeNumbers() {
        assertEquals(-3.0, parser.evaluate("(+ -1 -2)"));
        assertEquals(5.0, parser.evaluate("(- -5 -10)"));
        assertEquals(-20.0, parser.evaluate("(* -4 5)"));
    }

    @Test
    void testMultipleOperations() {
        assertEquals(11.0, parser.evaluate("(+ 1 (* 2 3) 4)"));
        assertTrue(Math.abs(2.4 - parser.evaluate("(/ (+ 10 2) 5)")) <= Math.ulp(1.0));
        assertEquals(500.0, parser.evaluate("(* (+ 2 3) (- 10 5) (/ 100 5))"));
    }
}
