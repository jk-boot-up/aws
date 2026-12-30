package com.jk.explore.aws.elasticache;

import java.util.HashMap;
import java.util.Map;

/** The big book in the office. It is always right, but opening it takes time. It counts how often that happens. */
final class BigBook {

    private final Map<String, String> pages = new HashMap<>(Map.of("feeding of the penguins", "at three"));
    private int opened;

    String look(String question) {
        opened++;
        return pages.getOrDefault(question, "nobody knows");
    }

    void change(String question, String answer) {
        pages.put(question, answer);
    }

    int opened() {
        return opened;
    }
}
