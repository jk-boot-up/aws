package com.jk.explore.aws.vpc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AddressesTest {

    @Test
    void aRangeEndsWhereItShould() {
        assertTrue(Addresses.contains("10.0.1.0/24", "10.0.1.255"));
        assertFalse(Addresses.contains("10.0.1.0/24", "10.0.2.0"));
    }

    @Test
    void zeroMeansEverybody() {
        assertTrue(Addresses.contains("0.0.0.0/0", "203.0.113.7"));
    }

    @Test
    void thirtyTwoMeansExactlyOne() {
        assertTrue(Addresses.contains("10.0.1.66/32", "10.0.1.66"));
        assertFalse(Addresses.contains("10.0.1.66/32", "10.0.1.67"));
    }
}
