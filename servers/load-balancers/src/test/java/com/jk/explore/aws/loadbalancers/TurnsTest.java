package com.jk.explore.aws.loadbalancers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TurnsTest {

    @Test
    void everybodyGetsTheSame() {
        Turns<String> turns = new Turns<>();
        List<String> served = IntStream.range(0, 6).mapToObj(n -> turns.next(List.of("a", "b", "c"), x -> 1)).toList();
        assertEquals(List.of("a", "b", "c", "a", "b", "c"), served);
    }

    @Test
    void weightsAreKept() {
        Turns<String> turns = new Turns<>();
        long trial = IntStream.range(0, 100).mapToObj(n -> turns.next(List.of("old", "new"), x -> x.equals("old") ? 9 : 1))
                .filter("new"::equals).count();
        assertEquals(10, trial);
    }
}
