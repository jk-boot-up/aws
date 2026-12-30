package com.jk.explore.aws.kinesis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class BeltsTest {

    @Test
    void theSameKeyAlwaysFindsTheSameBelt() {
        assertEquals(Belts.beltFor("Ana", 2), Belts.beltFor("Ana", 2));
        assertEquals(1, Belts.beltFor("Ana", 2));   // The story shows the same: Kinesis puts Ana onto belt 1.
        assertEquals(0, Belts.beltFor("Ben", 2));
    }

    @Test
    void manyKeysUseAllBelts() {
        assertEquals(8, IntStream.range(0, 80).map(n -> Belts.beltFor("runner " + n, 8)).distinct().count());
    }

    @Test
    void withTwiceAsManyBeltsABeltIsCutInTwo() {
        IntStream.range(0, 100).forEach(n ->
                assertTrue(Belts.beltFor("runner " + n, 4) / 2 == Belts.beltFor("runner " + n, 2)));
    }
}
