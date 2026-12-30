package com.jk.explore.aws.lambda;

/** Lambda is paid by memory and time, and by the number of calls. The unit for memory and time is the gigabyte-second. */
final class Bill {

    private Bill() {
    }

    static long gigabyteSeconds(long calls, double secondsEach, double gigabytes) {
        return Math.round(calls * secondsEach * gigabytes);
    }
}
