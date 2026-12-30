package com.jk.explore.aws.apigateway;

import java.util.function.LongSupplier;

/** A bucket of tokens. Every visitor takes one, and it is filled up again at a steady pace. */
final class Bucket {

    private final int size;
    private final double perSecond;
    private final LongSupplier milliseconds;
    private double tokens;
    private long filledAt;

    Bucket(int size, double perSecond, LongSupplier milliseconds) {
        this.size = size;
        this.perSecond = perSecond;
        this.milliseconds = milliseconds;
        this.tokens = size;
        this.filledAt = milliseconds.getAsLong();
    }

    synchronized boolean take() {
        long now = milliseconds.getAsLong();
        tokens = Math.min(size, tokens + (now - filledAt) / 1000.0 * perSecond);
        filledAt = now;
        if (tokens < 1) {
            return false;
        }
        tokens--;
        return true;
    }
}
