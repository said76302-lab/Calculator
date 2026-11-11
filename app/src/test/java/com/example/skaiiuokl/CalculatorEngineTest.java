package com.example.skaiiuokl;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CalculatorEngineTest {

    private CalculatorEngine engine;

    @Before
    public void setUp() {
        engine = new CalculatorEngine();
    }

    @Test
    public void testAddition() {
        // 12 + 8 = 20 (matching screenshot)
        engine.inputDigit('1');
        engine.inputDigit('2');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('8');
        engine.calculateEquals("Cannot divide by zero");

        assertEquals("20", engine.getDisplayValue());
        assertEquals("12 + 8 =", engine.getExpressionText());
        assertEquals(1, engine.getHistoryList().size());
        assertEquals("12 + 8 =", engine.getHistoryList().get(0).getExpression());
        assertEquals("20", engine.getHistoryList().get(0).getResult());
    }

    @Test
    public void testSubtraction() {
        engine.inputDigit('9');
        engine.performBinaryOperator(CalculatorEngine.Operator.SUBTRACT, "Cannot divide by zero");
        engine.inputDigit('4');
        engine.calculateEquals("Cannot divide by zero");

        assertEquals("5", engine.getDisplayValue());
        assertEquals("9 − 4 =", engine.getExpressionText());
    }

    @Test
    public void testMultiplication() {
        engine.inputDigit('6');
        engine.performBinaryOperator(CalculatorEngine.Operator.MULTIPLY, "Cannot divide by zero");
        engine.inputDigit('7');
        engine.calculateEquals("Cannot divide by zero");

        assertEquals("42", engine.getDisplayValue());
        assertEquals("6 × 7 =", engine.getExpressionText());
    }

    @Test
    public void testDivision() {
        engine.inputDigit('8');
        engine.performBinaryOperator(CalculatorEngine.Operator.DIVIDE, "Cannot divide by zero");
        engine.inputDigit('2');
        engine.calculateEquals("Cannot divide by zero");

        assertEquals("4", engine.getDisplayValue());
        assertEquals("8 ÷ 2 =", engine.getExpressionText());
    }

    @Test
    public void testDivisionByZero() {
        engine.inputDigit('5');
        engine.performBinaryOperator(CalculatorEngine.Operator.DIVIDE, "Cannot divide by zero");
        engine.inputDigit('0');
        engine.calculateEquals("Cannot divide by zero");

        assertTrue(engine.isError());
        assertEquals("Cannot divide by zero", engine.getDisplayValue());
    }

    @Test
    public void testReciprocal() {
        // 8 -> 1/x -> 0.125 (matching screenshot 2)
        engine.inputDigit('8');
        engine.performReciprocal("Cannot divide by zero");

        assertEquals("0.125", engine.getDisplayValue());
        assertEquals("1/(8)", engine.getExpressionText());
        assertFalse(engine.getHistoryList().isEmpty());
        assertEquals("1/(8)", engine.getHistoryList().get(0).getExpression());
        assertEquals("0.125", engine.getHistoryList().get(0).getResult());
    }

    @Test
    public void testSquare() {
        engine.inputDigit('5');
        engine.performSquare();

        assertEquals("25", engine.getDisplayValue());
        assertEquals("sqr(5)", engine.getExpressionText());
    }

    @Test
    public void testSquareRoot() {
        engine.inputDigit('4');
        engine.inputDigit('9');
        engine.performSquareRoot("Invalid input");

        assertEquals("7", engine.getDisplayValue());
        assertEquals("√(49)", engine.getExpressionText());
    }

    @Test
    public void testSquareRootNegative() {
        engine.inputDigit('9');
        engine.negate();
        engine.performSquareRoot("Invalid input");

        assertTrue(engine.isError());
        assertEquals("Invalid input", engine.getDisplayValue());
    }

    @Test
    public void testPercent() {
        // 200 + 10% = 20
        engine.inputDigit('2');
        engine.inputDigit('0');
        engine.inputDigit('0');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('1');
        engine.inputDigit('0');
        engine.performPercent();
        engine.calculateEquals("Cannot divide by zero");

        assertEquals("220", engine.getDisplayValue());
    }

    @Test
    public void testBackspace() {
        engine.inputDigit('1');
        engine.inputDigit('2');
        engine.inputDigit('3');
        engine.inputBackspace();
        assertEquals("12", engine.getDisplayValue());

        engine.inputBackspace();
        assertEquals("1", engine.getDisplayValue());

        engine.inputBackspace();
        assertEquals("0", engine.getDisplayValue());
    }

    @Test
    public void testClearEntryAndClear() {
        engine.inputDigit('1');
        engine.inputDigit('5');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('9');
        engine.clearEntry();
        assertEquals("0", engine.getDisplayValue());

        engine.inputDigit('4');
        engine.calculateEquals("Cannot divide by zero");
        assertEquals("19", engine.getDisplayValue());

        engine.clear();
        assertEquals("0", engine.getDisplayValue());
        assertEquals("", engine.getExpressionText());
    }

    @Test
    public void testSequentialExecution() {
        // In standard sequential mode: 2 + 3 * 4 = (2 + 3) * 4 = 5 * 4 = 20
        engine.inputDigit('2');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('3');
        engine.performBinaryOperator(CalculatorEngine.Operator.MULTIPLY, "Cannot divide by zero");
        // Intermediate result is 5
        assertEquals("5", engine.getDisplayValue());

        engine.inputDigit('4');
        engine.calculateEquals("Cannot divide by zero");
        assertEquals("20", engine.getDisplayValue());
    }

    @Test
    public void testHistoryClear() {
        engine.inputDigit('4');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('6');
        engine.calculateEquals("Cannot divide by zero");

        assertEquals(1, engine.getHistoryList().size());
        engine.clearHistory();
        assertEquals(0, engine.getHistoryList().size());
    }

    @Test
    public void testMemoryOperations() {
        assertFalse(engine.hasMemory());

        // Store 42 into memory (MS)
        engine.inputDigit('4');
        engine.inputDigit('2');
        engine.memoryStore();
        assertTrue(engine.hasMemory());

        // Clear display (C) and Recall (MR)
        engine.clear();
        assertEquals("0", engine.getDisplayValue());
        engine.memoryRecall();
        assertEquals("42", engine.getDisplayValue());

        // Add 8 to memory (M+) -> 42 + 8 = 50
        engine.clear();
        engine.inputDigit('8');
        engine.memoryAdd();
        engine.clear();
        engine.memoryRecall();
        assertEquals("50", engine.getDisplayValue());

        // Subtract 15 from memory (M-) -> 50 - 15 = 35
        engine.clear();
        engine.inputDigit('1');
        engine.inputDigit('5');
        engine.memorySubtract();
        engine.clear();
        engine.memoryRecall();
        assertEquals("35", engine.getDisplayValue());

        // Clear memory (MC)
        engine.memoryClear();
        assertFalse(engine.hasMemory());
    }

    @Test
    public void testStateSaveAndRestore() {
        // Perform calculation: 25 + 75 = 100
        engine.inputDigit('2');
        engine.inputDigit('5');
        engine.performBinaryOperator(CalculatorEngine.Operator.ADD, "Cannot divide by zero");
        engine.inputDigit('7');
        engine.inputDigit('5');
        engine.calculateEquals("Cannot divide by zero");
        engine.memoryStore();

        assertEquals("100", engine.getDisplayValue());
        assertEquals("25 + 75 =", engine.getExpressionText());
        assertEquals(1, engine.getHistoryList().size());
        assertTrue(engine.hasMemory());

        // Save state
        CalculatorEngine.State savedState = engine.saveState();

        // Create new engine and restore
        CalculatorEngine newEngine = new CalculatorEngine();
        newEngine.restoreState(savedState);

        assertEquals("100", newEngine.getDisplayValue());
        assertEquals("25 + 75 =", newEngine.getExpressionText());
        assertEquals(1, newEngine.getHistoryList().size());
        assertTrue(newEngine.hasMemory());

        // Memory recall in new engine
        newEngine.clear();
        newEngine.memoryRecall();
        assertEquals("100", newEngine.getDisplayValue());
    }
}
