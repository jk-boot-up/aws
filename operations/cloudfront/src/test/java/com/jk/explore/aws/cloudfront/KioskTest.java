package com.jk.explore.aws.cloudfront;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class KioskTest {

    private final AtomicReference<Instant> clock = new AtomicReference<>(Instant.EPOCH);
    private final PrintingHouse house = new PrintingHouse();
    private final Kiosk kiosk = new Kiosk(house, Duration.ofHours(1), clock::get, null);

    @Test
    void onlyTheFirstReaderNeedsATrip() {
        house.print("/a", "text");
        kiosk.ask("/a");
        kiosk.ask("/a");
        assertEquals(1, house.trips());
    }

    @Test
    void afterItsTimeThePageIsFetchedAgain() {
        house.print("/a", "old");
        kiosk.ask("/a");
        house.print("/a", "new");
        assertEquals("old", kiosk.ask("/a"));
        clock.set(Instant.EPOCH.plus(Duration.ofHours(1)));
        assertEquals("new", kiosk.ask("/a"));
    }

    @Test
    void subscribersNeedATicket() {
        house.print("/subscribers/a", "text");
        assertEquals("sorry, not without a valid ticket", kiosk.ask("/subscribers/a"));
        assertEquals(0, house.trips());
    }
}
