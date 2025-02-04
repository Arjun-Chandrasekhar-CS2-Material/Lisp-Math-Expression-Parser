package lisp;

import java.util.Stack;

/**
 * A parser for evaluating basic Lisp-style mathematical expressions.
 * Supports addition, subtraction, multiplication, and division.
 * 
 * This class utilizes two stacks for parsing and evaluating expressions.
 * 
 * Exceptions:
 * - Throws IllegalArgumentException for malformed expressions.
 * - Throws ArithmeticException for division by zero.
 */
public class LispMathParser {
    private Stack<Double> operandStack;
    private Stack<String> operatorStack;

    /**
     * Evaluates a given Lisp-style mathematical expression.
     *
     * @param expression the Lisp expression to evaluate
     * @return the computed result as a double
     * @throws IllegalArgumentException if the expression is malformed
     * @throws ArithmeticException if division by zero occurs
     */
    public double evaluate(String expression) {
        // Fill in this method
        return 0.0;
    }

    public static void main(String[] args) {
        LispMathParser parser = new LispMathParser();
        System.out.println(parser.evaluate("(+ 1 2 3)"));
    }
}
