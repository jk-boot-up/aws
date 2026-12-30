package com.jk.explore.aws.lambda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** A function is an ordinary class, so it can be tested like one, without Lambda. */
class PorterTest {

    @Test
    void theAnswerNamesTheGuestAndTheWish() {
        assertEquals("good evening Ada, here is the key", ring(new Porter(), "Ada", "the key").get("answer"));
    }

    @Test
    void thePorterRemembersAsLongAsHeIsAwake() {
        Porter porter = new Porter();
        assertEquals(true, ring(porter, "Ada", "the key").get("gotDressed"));
        Map<String, Object> second = ring(porter, "Carl", "a towel");
        assertEquals(false, second.get("gotDressed"));
        assertEquals(2, second.get("guests"));
    }

    @Test
    void nobodyGetsTheMoon() {
        assertThrows(IllegalArgumentException.class, () -> ring(new Porter(), "Emil", "the moon"));
    }

    private static Map<String, Object> ring(Porter porter, String guest, String wish) {
        return porter.handleRequest(Map.of("guest", guest, "wish", wish), null);
    }
}
