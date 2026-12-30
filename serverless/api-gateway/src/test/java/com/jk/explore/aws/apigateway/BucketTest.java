package com.jk.explore.aws.apigateway;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class BucketTest {

    private final AtomicLong clock = new AtomicLong();
    private final Bucket bucket = new Bucket(2, 1.0, clock::get);

    @Test
    void afterTheBurstItIsEmpty() {
        assertTrue(bucket.take() && bucket.take());
        assertFalse(bucket.take());
    }

    @Test
    void itFillsUpAgainButNeverOverflows() {
        bucket.take();
        bucket.take();
        clock.set(60_000);
        assertTrue(bucket.take() && bucket.take());
        assertFalse(bucket.take());
    }
}
