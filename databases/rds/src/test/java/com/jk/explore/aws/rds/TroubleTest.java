package com.jk.explore.aws.rds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TroubleTest {

    @Test
    void whenNobodyAnswersItIsWorthTryingAgain() {
        assertTrue(new Trouble("08001").advice().contains("try again"));
        assertTrue(new Trouble("57P01").advice().contains("try again"));
    }

    @Test
    void aMistakeStaysAMistake() {
        assertTrue(new Trouble("42601").advice().contains("will not help"));
        assertEquals("that stands in the book already", new Trouble("23505").advice());
    }
}
