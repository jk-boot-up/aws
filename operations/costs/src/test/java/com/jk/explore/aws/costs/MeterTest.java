package com.jk.explore.aws.costs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MeterTest {

    @Test
    void aMonthHasMoreHoursThanOneThinks() {
        assertEquals(720, Meter.hours(30, 24));
        assertEquals(69, Meter.savedPercent(720, 220));
    }
}
