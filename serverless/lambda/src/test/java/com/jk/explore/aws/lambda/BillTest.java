package com.jk.explore.aws.lambda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BillTest {

    @Test
    void onlyTheTimeOfTheWorkCounts() {
        assertEquals(30, Bill.gigabyteSeconds(300, 0.2, 0.5));
        assertEquals(14_400, Bill.gigabyteSeconds(1, 8 * 3600, 0.5));
    }

    @Test
    void noGuestNoBill() {
        assertEquals(0, Bill.gigabyteSeconds(0, 0.2, 0.5));
    }
}
