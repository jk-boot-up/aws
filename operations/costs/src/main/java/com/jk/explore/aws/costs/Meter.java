package com.jk.explore.aws.costs;

/** Counts hours. Most things at AWS cost money for every hour in which they exist, and not only when somebody uses them. */
final class Meter {

    private Meter() {
    }

    static int hours(int days, int hoursEachDay) {
        return days * hoursEachDay;
    }

    static long savedPercent(int before, int after) {
        return Math.round(100.0 * (before - after) / before);
    }
}
