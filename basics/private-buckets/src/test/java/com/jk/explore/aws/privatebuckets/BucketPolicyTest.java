package com.jk.explore.aws.privatebuckets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BucketPolicyTest {

    @Test
    void oneShelfIsFine() {
        assertFalse(BucketPolicy.opensEverything(BucketPolicy.everybodyMayRead("vault", "leaflets/*"), "vault"));
    }

    @Test
    void oneStarTooManyIsNoticed() {
        assertTrue(BucketPolicy.opensEverything(BucketPolicy.everybodyMayRead("vault", "*"), "vault"));
    }

    @Test
    void theNoteNamesTheShelf() {
        assertTrue(BucketPolicy.everybodyMayRead("vault", "leaflets/*").contains("arn:aws:s3:::vault/leaflets/*"));
    }
}
