package com.jk.explore.aws.cloudfront;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import org.junit.jupiter.api.Test;

class SignPostTest {

    @Test
    void theSecondOneIsOnlyForEmergencies() {
        assertEquals("river", SignPost.choose("river", "hill", Set.of()));
        assertEquals("hill", SignPost.choose("river", "hill", Set.of("river")));
        assertEquals("river", SignPost.choose("river", "hill", Set.of("river", "hill")));
    }
}
