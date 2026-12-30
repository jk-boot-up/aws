package com.jk.explore.aws.eventbridge;

/** Something that has happened. It is told in the past, and it does not say what anybody should do about it. */
record News(String kind, String detail) {

    static News wedding(String couple) {
        return new News("wedding", "{\"couple\": \"%s\"}".formatted(couple));
    }

    static News fire(String address, int floor) {
        return new News("fire", "{\"address\": \"%s\", \"floor\": %d}".formatted(address, floor));
    }
}
