package com.example.skaiiuokl;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Calculator Engine built completely from scratch without 3rd-party libraries.
 * Implements standard sequential execution (Windows Calculator Standard mode).
 */
public class CalculatorEngine {

    public enum Operator {
        NONE(""),
        ADD("+"),
        SUBTRACT("−"),
        MULTIPLY("×"),
        DIVIDE("÷");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    private static final int MAX_DIGITS = 16;
    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);

    private String currentInput = "0";
    private BigDecimal accumulator = null;
    private Operator pendingOperator = Operator.NONE;
    private String expressionText = "";
    private boolean isNewNumber = true;
    private boolean isError = false;
    private String errorMessage = "";

    // Repeated equals state
    private BigDecimal lastOperand = null;
    private Operator lastOperator = Operator.NONE;

    private BigDecimal memory = null;
    private final List<HistoryItem> historyList = new ArrayList<>();

    public interface OnEngineChangeListener {
        void onStateChanged(String display, String expression, boolean isError);
    }

    private OnEngineChangeListener listener;

    public void setListener(OnEngineChangeListener listener) {
        this.listener = listener;
        notifyStateChanged();
    }

    private void notifyStateChanged() {
        if (listener != null) {
            listener.onStateChanged(getDisplayValue(), expressionText, isError);
        }
    }

    public String getDisplayValue() {
        if (isError) {
            return errorMessage;
        }
        return currentInput;
    }

    public String getExpressionText() {
        return expressionText;
    }

    public boolean isError() {
        return isError;
    }

    public List<HistoryItem> getHistoryList() {
        return Collections.unmodifiableList(historyList);
    }

    public void clearHistory() {
        historyList.clear();
    }

    /**
     * Input a digit (0-9).
     */
    public void inputDigit(char digit) {
        if (!Character.isDigit(digit)) return;

        if (isError) {
            clear();
        }

        if (isNewNumber) {
            currentInput = String.valueOf(digit);
            isNewNumber = false;
        } else {
            // Prevent inputting more digits than display limit
            String digitsOnly = currentInput.replace("-", "").replace(".", "");
            if (digitsOnly.length() >= MAX_DIGITS) {
                return;
            }

            if ("0".equals(currentInput)) {
                currentInput = String.valueOf(digit);
            } else {
                currentInput += digit;
            }
        }
        notifyStateChanged();
    }

    /**
     * Input decimal point / comma.
     */
    public void inputDecimal() {
        if (isError) {
            clear();
        }

        if (isNewNumber) {
            currentInput = "0.";
            isNewNumber = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        notifyStateChanged();
    }

    /**
     * Delete last entered character (Backspace ⌫).
     */
    public void inputBackspace() {
        if (isError) {
            clear();
            return;
        }

        if (isNewNumber) {
            return;
        }

        if (currentInput.length() > 0) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.isEmpty() || "-".equals(currentInput)) {
                currentInput = "0";
                isNewNumber = true;
            }
        } else {
            currentInput = "0";
            isNewNumber = true;
        }
        notifyStateChanged();
    }

    /**
     * Clear Entry (CE) - resets only the current entry.
     */
    public void clearEntry() {
        if (isError) {
            clear();
            return;
        }
        currentInput = "0";
        isNewNumber = true;
        notifyStateChanged();
    }

    /**
     * Clear (C) - resets all calculator states.
     */
    public void clear() {
        currentInput = "0";
        accumulator = null;
        pendingOperator = Operator.NONE;
        expressionText = "";
        isNewNumber = true;
        isError = false;
        errorMessage = "";
        lastOperand = null;
        lastOperator = Operator.NONE;
        notifyStateChanged();
    }

    /**
     * Negate sign (+/-).
     */
    public void negate() {
        if (isError) return;

        if ("0".equals(currentInput)) return;

        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
        notifyStateChanged();
    }

    /**
     * Perform square root (√x).
     */
    public void performSquareRoot(String errorInvalidInput) {
        if (isError) return;

        try {
            BigDecimal val = parseBigDecimal(currentInput);
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                setError(errorInvalidInput != null ? errorInvalidInput : "Invalid input");
                return;
            }

            double d = val.doubleValue();
            double res = Math.sqrt(d);
            BigDecimal resultBd = new BigDecimal(res, MC);

            String oldInput = formatNumber(val);
            expressionText = "√(" + oldInput + ")";
            currentInput = formatNumber(resultBd);
            historyList.add(new HistoryItem(expressionText, currentInput));
            isNewNumber = true;
            notifyStateChanged();
        } catch (Exception e) {
            setError(errorInvalidInput != null ? errorInvalidInput : "Invalid input");
        }
    }

    /**
     * Perform square (x²).
     */
    public void performSquare() {
        if (isError) return;

        try {
            BigDecimal val = parseBigDecimal(currentInput);
            BigDecimal result = val.multiply(val, MC);

            String oldInput = formatNumber(val);
            expressionText = "sqr(" + oldInput + ")";
            currentInput = formatNumber(result);
            historyList.add(new HistoryItem(expressionText, currentInput));
            isNewNumber = true;
            notifyStateChanged();
        } catch (Exception e) {
            setError("Overflow");
        }
    }

    /**
     * Perform reciprocal (1/x).
     */
    public void performReciprocal(String errorDivideZero) {
        if (isError) return;

        try {
            BigDecimal val = parseBigDecimal(currentInput);
            if (val.compareTo(BigDecimal.ZERO) == 0) {
                setError(errorDivideZero != null ? errorDivideZero : "Cannot divide by zero");
                return;
            }

            BigDecimal result = BigDecimal.ONE.divide(val, MC);
            String oldInput = formatNumber(val);
            expressionText = "1/(" + oldInput + ")";
            currentInput = formatNumber(result);
            historyList.add(new HistoryItem(expressionText, currentInput));
            isNewNumber = true;
            notifyStateChanged();
        } catch (Exception e) {
            setError(errorDivideZero != null ? errorDivideZero : "Cannot divide by zero");
        }
    }

    /**
     * Perform percentage (%).
     */
    public void performPercent() {
        if (isError) return;

        try {
            BigDecimal val = parseBigDecimal(currentInput);
            BigDecimal percentVal;

            if (accumulator != null && pendingOperator != Operator.NONE) {
                // e.g., 200 + 10% -> 10% of 200 = 20
                percentVal = accumulator.multiply(val, MC).divide(BigDecimal.valueOf(100), MC);
            } else {
                // Standalone 50% -> 0.5
                percentVal = val.divide(BigDecimal.valueOf(100), MC);
            }

            currentInput = formatNumber(percentVal);
            isNewNumber = true;
            notifyStateChanged();
        } catch (Exception e) {
            setError("Error");
        }
    }

    /**
     * Perform binary operator (+, −, ×, ÷).
     */
    public void performBinaryOperator(Operator op, String errorDivideZero) {
        if (isError) return;

        BigDecimal currentVal = parseBigDecimal(currentInput);

        if (accumulator == null) {
            accumulator = currentVal;
        } else if (!isNewNumber && pendingOperator != Operator.NONE) {
            // Sequential execution: evaluate previous operation immediately
            BigDecimal result = executeOperation(accumulator, currentVal, pendingOperator, errorDivideZero);
            if (isError) return;
            accumulator = result;
            currentInput = formatNumber(result);
        }

        pendingOperator = op;
        expressionText = formatNumber(accumulator) + " " + op.getSymbol();
        isNewNumber = true;
        lastOperand = null;
        lastOperator = Operator.NONE;
        notifyStateChanged();
    }

    /**
     * Perform equals (=).
     */
    public void calculateEquals(String errorDivideZero) {
        if (isError) return;

        BigDecimal currentVal = parseBigDecimal(currentInput);

        if (pendingOperator != Operator.NONE && accumulator != null) {
            String historyExpr = formatNumber(accumulator) + " " + pendingOperator.getSymbol() + " " + formatNumber(currentVal) + " =";
            BigDecimal result = executeOperation(accumulator, currentVal, pendingOperator, errorDivideZero);
            if (isError) return;

            String resultStr = formatNumber(result);
            historyList.add(new HistoryItem(historyExpr, resultStr));

            expressionText = historyExpr;
            currentInput = resultStr;
            lastOperand = currentVal;
            lastOperator = pendingOperator;
            accumulator = result;
            pendingOperator = Operator.NONE;
            isNewNumber = true;
            notifyStateChanged();
        } else if (lastOperator != Operator.NONE && lastOperand != null) {
            // Repeat last operation on consecutive equals presses
            String historyExpr = formatNumber(currentVal) + " " + lastOperator.getSymbol() + " " + formatNumber(lastOperand) + " =";
            BigDecimal result = executeOperation(currentVal, lastOperand, lastOperator, errorDivideZero);
            if (isError) return;

            String resultStr = formatNumber(result);
            historyList.add(new HistoryItem(historyExpr, resultStr));

            expressionText = historyExpr;
            currentInput = resultStr;
            accumulator = result;
            isNewNumber = true;
            notifyStateChanged();
        }
    }

    /**
     * Restore a value from a selected history item.
     */
    public void restoreFromHistory(HistoryItem item) {
        if (item == null) return;
        currentInput = item.getResult();
        expressionText = item.getExpression();
        isNewNumber = true;
        isError = false;
        notifyStateChanged();
    }

    private BigDecimal executeOperation(BigDecimal a, BigDecimal b, Operator op, String errorDivideZero) {
        try {
            switch (op) {
                case ADD:
                    return a.add(b, MC);
                case SUBTRACT:
                    return a.subtract(b, MC);
                case MULTIPLY:
                    return a.multiply(b, MC);
                case DIVIDE:
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        setError(errorDivideZero != null ? errorDivideZero : "Cannot divide by zero");
                        return BigDecimal.ZERO;
                    }
                    return a.divide(b, MC);
                default:
                    return b;
            }
        } catch (ArithmeticException e) {
            setError(errorDivideZero != null ? errorDivideZero : "Cannot divide by zero");
            return BigDecimal.ZERO;
        }
    }

    private void setError(String msg) {
        isError = true;
        errorMessage = msg;
        currentInput = msg;
        accumulator = null;
        pendingOperator = Operator.NONE;
        isNewNumber = true;
        notifyStateChanged();
    }

    private BigDecimal parseBigDecimal(String s) {
        try {
            return new BigDecimal(s.replace(',', '.'));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public static String formatNumber(BigDecimal bd) {
        if (bd == null) return "0";
        BigDecimal stripped = bd.stripTrailingZeros();
        String plain = stripped.toPlainString();
        // Avoid -0
        if ("-0".equals(plain)) {
            plain = "0";
        }
        return plain;
    }

    // --- Memory Operations ---

    public boolean hasMemory() {
        return memory != null;
    }

    public BigDecimal getMemory() {
        return memory;
    }

    public void memoryClear() {
        memory = null;
        notifyStateChanged();
    }

    public void memoryRecall() {
        if (memory != null) {
            currentInput = formatNumber(memory);
            isNewNumber = true;
            notifyStateChanged();
        }
    }

    public void memoryStore() {
        if (isError) return;
        memory = parseBigDecimal(currentInput);
        isNewNumber = true;
        notifyStateChanged();
    }

    public void memoryAdd() {
        if (isError) return;
        BigDecimal currentVal = parseBigDecimal(currentInput);
        if (memory == null) {
            memory = currentVal;
        } else {
            memory = memory.add(currentVal, MC);
        }
        isNewNumber = true;
        notifyStateChanged();
    }

    public void memorySubtract() {
        if (isError) return;
        BigDecimal currentVal = parseBigDecimal(currentInput);
        if (memory == null) {
            memory = currentVal.negate();
        } else {
            memory = memory.subtract(currentVal, MC);
        }
        isNewNumber = true;
        notifyStateChanged();
    }

    // --- State Persistence (for screen rotation / configuration changes) ---

    public static class State implements java.io.Serializable {
        private static final long serialVersionUID = 1L;

        public String currentInput;
        public String accumulator;
        public String pendingOperator;
        public String expressionText;
        public boolean isNewNumber;
        public boolean isError;
        public String errorMessage;
        public String lastOperand;
        public String lastOperator;
        public String memory;
        public ArrayList<HistoryItem> historyList;
    }

    public State saveState() {
        State state = new State();
        state.currentInput = this.currentInput;
        state.accumulator = this.accumulator != null ? this.accumulator.toString() : null;
        state.pendingOperator = this.pendingOperator.name();
        state.expressionText = this.expressionText;
        state.isNewNumber = this.isNewNumber;
        state.isError = this.isError;
        state.errorMessage = this.errorMessage;
        state.lastOperand = this.lastOperand != null ? this.lastOperand.toString() : null;
        state.lastOperator = this.lastOperator.name();
        state.memory = this.memory != null ? this.memory.toString() : null;
        state.historyList = new ArrayList<>(this.historyList);
        return state;
    }

    public void restoreState(State state) {
        if (state == null) return;
        this.currentInput = state.currentInput != null ? state.currentInput : "0";
        this.accumulator = state.accumulator != null ? new BigDecimal(state.accumulator) : null;
        try {
            this.pendingOperator = state.pendingOperator != null ? Operator.valueOf(state.pendingOperator) : Operator.NONE;
        } catch (IllegalArgumentException e) {
            this.pendingOperator = Operator.NONE;
        }
        this.expressionText = state.expressionText != null ? state.expressionText : "";
        this.isNewNumber = state.isNewNumber;
        this.isError = state.isError;
        this.errorMessage = state.errorMessage != null ? state.errorMessage : "";
        this.lastOperand = state.lastOperand != null ? new BigDecimal(state.lastOperand) : null;
        try {
            this.lastOperator = state.lastOperator != null ? Operator.valueOf(state.lastOperator) : Operator.NONE;
        } catch (IllegalArgumentException e) {
            this.lastOperator = Operator.NONE;
        }
        this.memory = state.memory != null ? new BigDecimal(state.memory) : null;
        this.historyList.clear();
        if (state.historyList != null) {
            this.historyList.addAll(state.historyList);
        }
        notifyStateChanged();
    }
}
