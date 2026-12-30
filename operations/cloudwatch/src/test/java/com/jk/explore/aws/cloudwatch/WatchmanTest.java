package com.jk.explore.aws.cloudwatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.cloudwatch.model.ComparisonOperator;
import software.amazon.awssdk.services.cloudwatch.model.MetricAlarm;
import software.amazon.awssdk.services.cloudwatch.model.StateValue;

class WatchmanTest {

    @Test
    void oneHighValueIsNotEnough() {
        assertEquals(StateValue.OK, look("breaching", 12.0, 25.0, 12.0));
    }

    @Test
    void twoAreEnoughAndTheyNeedNotBeNeighbours() {
        assertEquals(StateValue.ALARM, look("breaching", 16.0, 12.0, 16.0));
    }

    @Test
    void exactlyTheLimitIsStillFine() {
        assertEquals(StateValue.OK, look("breaching", 15.0, 15.0, 15.0));
    }

    @Test
    void whatSilenceMeansIsWrittenInTheRule() {
        assertEquals(StateValue.ALARM, look("breaching", 12.0, null, null));
        assertEquals(StateValue.OK, look("notBreaching", 12.0, null, null));
        assertEquals(StateValue.INSUFFICIENT_DATA, look("missing", null, null, null));
    }

    private static StateValue look(String silence, Double... minutes) {
        return new Watchman(MetricAlarm.builder().comparisonOperator(ComparisonOperator.GREATER_THAN_THRESHOLD).threshold(15.0)
                .evaluationPeriods(3).datapointsToAlarm(2).treatMissingData(silence).build()).look(Arrays.asList(minutes));
    }
}
