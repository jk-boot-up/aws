package com.jk.explore.aws.secrets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DoorTest {

    @Test
    void theOneBeforeStillOpens() {
        Door door = new Door("old");
        door.learn("new");
        assertTrue(door.opens("old") && door.opens("new"));
    }

    @Test
    void theOneBeforeThatDoesNot() {
        Door door = new Door("very old");
        door.learn("old");
        door.learn("new");
        assertFalse(door.opens("very old"));
    }
}
