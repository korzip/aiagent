package com.korzip.aiagent.tool;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UtilityToolsTest {

    private final UtilityTools utilityTools = new UtilityTools();

    @Test
    void shouldSupportKoreanMultiplyOperator() {
        UtilityTools.CalculationResult result = utilityTools.calculate(37, "곱하기", 12);

        assertThat(result.result()).isEqualTo(444.0);
    }

    @Test
    void shouldSupportKoreanDivideOperator() {
        UtilityTools.CalculationResult result = utilityTools.calculate(24, "나누기", 6);

        assertThat(result.result()).isEqualTo(4.0);
    }
}
