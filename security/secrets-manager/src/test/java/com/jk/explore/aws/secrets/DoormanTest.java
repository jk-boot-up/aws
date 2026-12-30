package com.jk.explore.aws.secrets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class DoormanTest {

    @Test
    void heAsksOnceAnHour() {
        AtomicLong minutes = new AtomicLong();
        AtomicReference<String> safe = new AtomicReference<>("old");
        Doorman doorman = new Doorman(safe::get, minutes::get);
        doorman.password();
        safe.set("new");
        minutes.set(59);
        assertEquals("old", doorman.password());
        minutes.set(60);
        assertEquals("new", doorman.password());
        assertEquals(2, doorman.questions());
    }
}
