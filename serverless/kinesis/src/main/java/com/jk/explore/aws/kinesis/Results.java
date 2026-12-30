package com.jk.explore.aws.kinesis;

import java.util.HashSet;
import java.util.Set;

/** The list of results. It may receive the same time twice, and still keeps it only once. */
final class Results {

    private final Set<String> times = new HashSet<>();
    private int received;

    void write(String time) {
        received++;
        times.add(time);
    }

    int received() {
        return received;
    }

    int different() {
        return times.size();
    }
}
