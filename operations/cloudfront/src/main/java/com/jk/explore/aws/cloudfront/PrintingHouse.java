package com.jk.explore.aws.cloudfront;

import java.util.HashMap;
import java.util.Map;

/** Where the paper is made (the origin). Every trip to it is long, so it counts them. */
final class PrintingHouse {

    private final Map<String, String> pages = new HashMap<>();
    private int trips;

    void print(String name, String text) {
        pages.put(name, text);
    }

    String fetch(String name) {
        trips++;
        return pages.getOrDefault(name, "no such page");
    }

    int trips() {
        return trips;
    }
}
