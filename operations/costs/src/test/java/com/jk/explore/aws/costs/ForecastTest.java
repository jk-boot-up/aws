package com.jk.explore.aws.costs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.budgets.model.Notification;
import software.amazon.awssdk.services.budgets.model.NotificationType;

class ForecastTest {

    private final Forecast tenth = new Forecast(10, 10, 30, 6);

    @Test
    void itGoesOnInAStraightLine() {
        assertEquals(18, tenth.endOfMonth());
    }

    @Test
    void lookingAheadRingsMuchEarlier() {
        assertTrue(tenth.rings(call(NotificationType.FORECASTED, 100)));
        assertFalse(tenth.rings(call(NotificationType.ACTUAL, 100)));
        assertTrue(tenth.rings(call(NotificationType.ACTUAL, 50)));
    }

    private static Notification call(NotificationType type, double percent) {
        return Notification.builder().notificationType(type).threshold(percent).build();
    }
}
