package com.jk.explore.aws.loadbalancers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HealthTest {

    private final Health health = new Health(2, 3);

    @Test
    void oneBadAnswerIsNotEnough() {
        health.answered(false);
        health.answered(false);
        health.answered(true);
        health.answered(false);
        health.answered(false);
        assertTrue(health.healthy());
    }

    @Test
    void threeInARowAreEnoughAndTwoGoodOnesBringHimBack() {
        for (int i = 0; i < 3; i++) {
            health.answered(false);
        }
        assertFalse(health.healthy());
        health.answered(true);
        assertFalse(health.healthy());
        health.answered(true);
        assertTrue(health.healthy());
    }
}
