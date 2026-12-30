package com.jk.explore.aws.ec2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ThermostatTest {

    private final Thermostat thermostat = new Thermostat(60, 2, 6);

    @Test
    void twiceAsManyGuestsNeedTwiceAsManyCounters() {
        assertEquals(4, thermostat.wanted(2, 120));
    }

    @Test
    void whenItIsQuietOnlyOneCloses() {
        assertEquals(4, thermostat.wanted(5, 10));
    }

    @Test
    void neverMoreAndNeverFewerThanAllowed() {
        assertEquals(6, thermostat.wanted(4, 500));
        assertEquals(2, thermostat.wanted(2, 0));
    }

    @Test
    void whenItIsJustRightNothingChanges() {
        assertEquals(3, thermostat.wanted(3, 60));
    }
}
