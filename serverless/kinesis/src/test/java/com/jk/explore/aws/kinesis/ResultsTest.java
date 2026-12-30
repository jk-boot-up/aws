package com.jk.explore.aws.kinesis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ResultsTest {

    @Test
    void theSameTimeTwiceCountsOnce() {
        Results results = new Results();
        results.write("Ana 10 km");
        results.write("Ana 10 km");
        assertEquals(2, results.received());
        assertEquals(1, results.different());
    }
}
