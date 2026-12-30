package com.jk.explore.aws.ecs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RoomTest {

    @Test
    void withFullStrengthNoneMayBeMissing() {
        Room room = new Room(100, 200);
        assertEquals(3, room.atLeast(3));
        assertEquals(6, room.atMost(3));
    }

    @Test
    void halvesAreRoundedToTheSafeSide() {
        Room room = new Room(50, 125);
        assertEquals(2, room.atLeast(3));
        assertEquals(3, room.atMost(3));
    }
}
