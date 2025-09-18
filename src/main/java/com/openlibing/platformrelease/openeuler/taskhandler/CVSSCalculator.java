package com.openlibing.platformrelease.openeuler.taskhandler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CVSSCalculator {

    private static final BigDecimal DEFAULT_BASE_SCORE = BigDecimal.ZERO;
    private static final int VECTOR_LENGTH = 8;
    private static final String UNCHANGED_SCOPE = "S:U";
    private static final String CHANGED_SCOPE = "S:C";
    private static final BigDecimal MAX_SCORE = new BigDecimal("10");
    private static final BigDecimal BASE_FACTOR = new BigDecimal("1.08");
    private static final BigDecimal UNCHANGE_IMPACT_FACTOR = new BigDecimal("6.42");
    private static final BigDecimal CHANGE_IMPACT_FACTOR1 = new BigDecimal("7.52");
    private static final BigDecimal CHANGE_IMPACT_FACTOR2 = new BigDecimal("0.029");
    private static final BigDecimal CHANGE_IMPACT_FACTOR3 = new BigDecimal("3.25");
    private static final BigDecimal CHANGE_IMPACT_FACTOR4 = new BigDecimal("0.02");
    private static final BigDecimal CHANGE_IMPACT_FACTOR5 = new BigDecimal("15");
    private static final BigDecimal ISC_FACTOR = BigDecimal.ONE;
    private static final BigDecimal EX_FACTOR = new BigDecimal("8.22");

    private static final String VECTOR_NONE = "None";

    private static Map<String, BigDecimal> metrics = new HashMap<>();
    private static Map<String, BigDecimal> unchangedPr = new HashMap<>();
    private static Map<String, BigDecimal> changedPr = new HashMap<>();

    static {
        // 初始化配置数据
        metrics.put("AV:N", new BigDecimal("0.85"));
        metrics.put("AV:A", new BigDecimal("0.62"));
        metrics.put("AV:L", new BigDecimal("0.55"));
        metrics.put("AV:P", new BigDecimal("0.2"));
        metrics.put("AC:L", new BigDecimal("0.77"));
        metrics.put("AC:H", new BigDecimal("0.44"));
        metrics.put("PR:N", new BigDecimal("0.85"));
        metrics.put("PR:L", new BigDecimal("0.62"));
        metrics.put("PR:H", new BigDecimal("0.27"));
        metrics.put("UI:N", new BigDecimal("0.85"));
        metrics.put("UI:R", new BigDecimal("0.62"));
        metrics.put("C:N", BigDecimal.ZERO);
        metrics.put("C:L", new BigDecimal("0.22"));
        metrics.put("C:H", new BigDecimal("0.56"));
        metrics.put("I:N", BigDecimal.ZERO);
        metrics.put("I:L", new BigDecimal("0.22"));
        metrics.put("I:H", new BigDecimal("0.56"));
        metrics.put("A:N", BigDecimal.ZERO);
        metrics.put("A:L", new BigDecimal("0.22"));
        metrics.put("A:H", new BigDecimal("0.56"));

        unchangedPr.put("PR:N", new BigDecimal("0.85"));
        unchangedPr.put("PR:L", new BigDecimal("0.62"));
        unchangedPr.put("PR:H", new BigDecimal("0.27"));

        changedPr.put("PR:N", new BigDecimal("0.85"));
        changedPr.put("PR:L", new BigDecimal("0.68"));
        changedPr.put("PR:H", new BigDecimal("0.5"));
    }

    public static double calculateCVSSV3BaseScore(String vector) {
        if (vector.equals(VECTOR_NONE)) {
            return DEFAULT_BASE_SCORE.doubleValue();
        }

        String[] vectors = vector.split("/");
        if (vectors.length != VECTOR_LENGTH) {
            return DEFAULT_BASE_SCORE.doubleValue();
        }

        String[] dealVectors = Arrays.stream(vectors)
                .toArray(String[]::new);

        String scope = dealVectors[4];

        BigDecimal avScore = getMetricOrDefault(dealVectors[0], DEFAULT_BASE_SCORE);
        BigDecimal acScore = getMetricOrDefault(dealVectors[1], DEFAULT_BASE_SCORE);
        BigDecimal uiScore = getMetricOrDefault(dealVectors[3], DEFAULT_BASE_SCORE);
        BigDecimal cScore = getMetricOrDefault(dealVectors[5], DEFAULT_BASE_SCORE);
        BigDecimal iScore = getMetricOrDefault(dealVectors[6], DEFAULT_BASE_SCORE);
        BigDecimal aScore = getMetricOrDefault(dealVectors[7], DEFAULT_BASE_SCORE);

        // 计算 iscBase
        BigDecimal iscBase = ISC_FACTOR.subtract(
                ISC_FACTOR.subtract(cScore)
                        .multiply(ISC_FACTOR.subtract(iScore))
                        .multiply(ISC_FACTOR.subtract(aScore))
        );

        if (iscBase.compareTo(BigDecimal.ZERO) <= 0) {
            return DEFAULT_BASE_SCORE.doubleValue();
        }

        if (scope.equals(UNCHANGED_SCOPE)) {
            BigDecimal prScore = getUnchangedPrOrDefault(dealVectors[2], DEFAULT_BASE_SCORE);
            BigDecimal exploitabilitySubScore = EX_FACTOR.multiply(avScore).multiply(acScore).multiply(prScore).multiply(uiScore);
            BigDecimal impactSubScore = UNCHANGE_IMPACT_FACTOR.multiply(iscBase);
            if (impactSubScore.compareTo(BigDecimal.ZERO) <= 0) {
                return DEFAULT_BASE_SCORE.doubleValue();
            }

            BigDecimal miniNum = impactSubScore.add(exploitabilitySubScore).min(MAX_SCORE);

            return roundup(miniNum).doubleValue();
        } else if (scope.equals(CHANGED_SCOPE)) {
            BigDecimal prScore = getChangedPrOrDefault(dealVectors[2], DEFAULT_BASE_SCORE);
            BigDecimal exploitabilitySubScore = EX_FACTOR.multiply(avScore).multiply(acScore).multiply(prScore).multiply(uiScore);

            BigDecimal res = iscBase.subtract(CHANGE_IMPACT_FACTOR4).pow(CHANGE_IMPACT_FACTOR5.intValue());
            BigDecimal impactSubScore = CHANGE_IMPACT_FACTOR1.multiply(iscBase.subtract(CHANGE_IMPACT_FACTOR2)).subtract(CHANGE_IMPACT_FACTOR3.multiply(res));
            if (impactSubScore.compareTo(BigDecimal.ZERO) <= 0) {
                return DEFAULT_BASE_SCORE.doubleValue();
            }

            BigDecimal miniNum = BASE_FACTOR.multiply(exploitabilitySubScore.add(impactSubScore)).min(MAX_SCORE);

            return roundup(miniNum).doubleValue();
        }

        return DEFAULT_BASE_SCORE.doubleValue();
    }

    private static BigDecimal getMetricOrDefault(String key, BigDecimal defaultValue) {
        return metrics.getOrDefault(key, defaultValue);
    }

    private static BigDecimal getUnchangedPrOrDefault(String key, BigDecimal defaultValue) {
        return unchangedPr.getOrDefault(key, defaultValue);
    }

    private static BigDecimal getChangedPrOrDefault(String key, BigDecimal defaultValue) {
        return changedPr.getOrDefault(key, defaultValue);
    }

    private static BigDecimal roundup(BigDecimal value) {
        // 放大 10 倍
        BigDecimal roundedValue = value.multiply(BigDecimal.TEN);
        // 向上取整
        BigDecimal ceilValue = BigDecimal.valueOf(Math.ceil(roundedValue.doubleValue()));
        // 除以 10 并四舍五入到 1 位
        return ceilValue.divide(BigDecimal.TEN, 1, RoundingMode.HALF_UP);
    }
}
