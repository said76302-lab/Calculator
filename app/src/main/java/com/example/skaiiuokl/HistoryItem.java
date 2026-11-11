package com.example.skaiiuokl;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a single calculation record in the history list.
 */
public class HistoryItem implements Serializable {
    private final String expression;
    private final String result;

    public HistoryItem(String expression, String result) {
        this.expression = expression;
        this.result = result;
    }

    public String getExpression() {
        return expression;
    }

    public String getResult() {
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HistoryItem that = (HistoryItem) o;
        return Objects.equals(expression, that.expression) && Objects.equals(result, that.result);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expression, result);
    }
}
