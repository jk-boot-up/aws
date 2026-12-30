package com.jk.explore.aws.ec2;

/**
 * Decides how many counters are needed. It works like a thermostat: you say how many guests one counter should have, and it
 * opens and closes counters until that is about right. At AWS this is called target tracking.
 */
final class Thermostat {

    private final int guestsPerCounter;
    private final int atLeast;
    private final int atMost;

    Thermostat(int guestsPerCounter, int atLeast, int atMost) {
        this.guestsPerCounter = guestsPerCounter;
        this.atLeast = atLeast;
        this.atMost = atMost;
    }

    /** Opens as many as are needed at once, but closes only one at a time: the next wave may be on its way. */
    int wanted(int open, int guestsAtEach) {
        int needed = (int) Math.ceil((double) open * guestsAtEach / guestsPerCounter);
        int careful = needed < open ? open - 1 : needed;
        return Math.clamp(careful, atLeast, atMost);
    }
}
