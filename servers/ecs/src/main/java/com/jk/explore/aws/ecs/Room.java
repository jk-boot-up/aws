package com.jk.explore.aws.ecs;

/** How many ploughs may be missing, and how many may be too many, while a new sheet is brought in. Both are given in percent. */
record Room(int minimumHealthyPercent, int maximumPercent) {

    /** Rounded up: rather one too many. */
    int atLeast(int wanted) {
        return Math.ceilDiv(wanted * minimumHealthyPercent, 100);
    }

    /** Rounded down: never more than allowed. */
    int atMost(int wanted) {
        return wanted * maximumPercent / 100;
    }
}
