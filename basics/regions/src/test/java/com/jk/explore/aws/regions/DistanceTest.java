package com.jk.explore.aws.regions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DistanceTest {

    @Test
    void theOtherSideOfTheWorldIsFarAway() {
        assertEquals(96, Distance.roundTripMillis(9600));
    }

    @Test
    void aNeighbourIsClose() {
        assertEquals(1, Distance.roundTripMillis(30));
    }

    @Test
    void nowhereToGoTakesNoTime() {
        assertEquals(0, Distance.roundTripMillis(0));
    }
}
