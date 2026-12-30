package com.jk.explore.aws.regions;

/** How long light needs through a glass cable. No computer can be faster than that, however much it costs. */
final class Distance {

    /** In glass, light travels about 200 kilometres in a millisecond. */
    private static final double KILOMETRES_PER_MILLISECOND = 200;

    private Distance() {
    }

    /** There and back along a straight line, rounded up. Real cables take detours, so real answers take longer. */
    static long roundTripMillis(double kilometres) {
        return (long) Math.ceil(2 * kilometres / KILOMETRES_PER_MILLISECOND);
    }
}
