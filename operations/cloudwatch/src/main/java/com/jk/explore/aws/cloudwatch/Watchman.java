package com.jk.explore.aws.cloudwatch;

import java.util.List;
import software.amazon.awssdk.services.cloudwatch.model.ComparisonOperator;
import software.amazon.awssdk.services.cloudwatch.model.MetricAlarm;
import software.amazon.awssdk.services.cloudwatch.model.StateValue;

/**
 * This class plays the part of CloudWatch that looks at the numbers. The stand-in keeps the rule, but never applies it.
 * So the watchman reads the rule, as it was written with Amazon's own library, and decides as the documentation describes.
 */
final class Watchman {

    private final MetricAlarm rule;

    Watchman(MetricAlarm rule) {
        if (rule.comparisonOperator() != ComparisonOperator.GREATER_THAN_THRESHOLD) {
            throw new IllegalArgumentException("the watchman only knows 'too high'");
        }
        this.rule = rule;
    }

    /** The values of the last minutes. A minute without a value counts as the rule says. */
    StateValue look(List<Double> minutes) {
        if (minutes.size() != rule.evaluationPeriods()) {
            throw new IllegalArgumentException("wanted: " + rule.evaluationPeriods() + " minutes");
        }
        if (rule.treatMissingData().equals("missing") && minutes.stream().allMatch(java.util.Objects::isNull)) {
            return StateValue.INSUFFICIENT_DATA;
        }
        long tooHigh = minutes.stream().filter(value -> value == null ? rule.treatMissingData().equals("breaching") : value > rule.threshold()).count();
        return tooHigh >= rule.datapointsToAlarm() ? StateValue.ALARM : StateValue.OK;
    }
}
