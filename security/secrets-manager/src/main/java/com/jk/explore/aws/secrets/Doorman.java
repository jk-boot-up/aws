package com.jk.explore.aws.secrets;

import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** Asks for the password, and remembers it for an hour. Every question to the safe takes time and costs a little. */
final class Doorman {

    private static final long REMEMBERS_MINUTES = 60;

    private final Supplier<String> safe;
    private final LongSupplier minutes;
    private String remembered;
    private long askedAt;
    private int questions;

    Doorman(Supplier<String> safe, LongSupplier minutes) {
        this.safe = safe;
        this.minutes = minutes;
    }

    String password() {
        if (remembered == null || minutes.getAsLong() - askedAt >= REMEMBERS_MINUTES) {
            remembered = safe.get();
            askedAt = minutes.getAsLong();
            questions++;
        }
        return remembered;
    }

    int questions() {
        return questions;
    }
}
