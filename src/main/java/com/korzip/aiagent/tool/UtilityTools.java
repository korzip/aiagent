package com.korzip.aiagent.tool;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class UtilityTools {

    @Tool(description = "Get the current server time in ISO-8601 format.")
    public TimeResult currentTime() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.systemDefault());
        return new TimeResult(ZoneId.systemDefault().getId(), now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }

    @Tool(description = "Perform a basic arithmetic calculation. Use this for precise math.")
    public CalculationResult calculate(
            @ToolParam(description = "The left-hand numeric value") double left,
            @ToolParam(description = "The operator. Supported values include +, -, *, /, add, subtract, multiply, divide, 더하기, 빼기, 곱하기, 나누기") String operator,
            @ToolParam(description = "The right-hand numeric value") double right
    ) {
        BigDecimal leftValue = BigDecimal.valueOf(left);
        BigDecimal rightValue = BigDecimal.valueOf(right);
        BigDecimal result = switch (normalize(operator)) {
            case "+", "add", "plus", "더하기", "플러스" -> leftValue.add(rightValue);
            case "-", "subtract", "minus", "빼기", "마이너스" -> leftValue.subtract(rightValue);
            case "*", "multiply", "times", "곱하기", "곱", "곱셈" -> leftValue.multiply(rightValue);
            case "/", "divide", "나누기", "나눗셈" -> {
                if (rightValue.compareTo(BigDecimal.ZERO) == 0) {
                    throw new IllegalArgumentException("Division by zero is not allowed.");
                }
                yield leftValue.divide(rightValue, MathContext.DECIMAL64);
            }
            default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
        };

        return new CalculationResult(left, operator, right, result.doubleValue());
    }

    private String normalize(String operator) {
        return operator == null ? "" : operator.trim().toLowerCase();
    }

    public record TimeResult(
            String timezone,
            String currentTime
    ) {
    }

    public record CalculationResult(
            double left,
            String operator,
            double right,
            double result
    ) {
    }
}
