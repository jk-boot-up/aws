package com.jk.explore.aws.kinesis;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** How Kinesis finds the belt for a key: a hash of the key, and every belt has an equal piece of all possible hashes. */
final class Belts {

    private static final BigInteger ALL = BigInteger.ONE.shiftLeft(128);

    private Belts() {
    }

    static int beltFor(String key, int belts) {
        try {
            byte[] hash = MessageDigest.getInstance("MD5").digest(key.getBytes(StandardCharsets.UTF_8));
            return new BigInteger(1, hash).multiply(BigInteger.valueOf(belts)).divide(ALL).intValue();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
