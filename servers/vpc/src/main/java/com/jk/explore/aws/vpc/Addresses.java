package com.jk.explore.aws.vpc;

/** Ranges of addresses, such as 10.0.1.0/24: the number says how many bits, counted from the left, have to be the same. */
final class Addresses {

    private Addresses() {
    }

    static boolean contains(String range, String address) {
        int free = 32 - exactness(range);
        return number(range.substring(0, range.indexOf('/'))) >> free == number(address) >> free;
    }

    static int exactness(String range) {
        return Integer.parseInt(range.substring(range.indexOf('/') + 1));
    }

    private static long number(String address) {
        long number = 0;
        for (String part : address.split("\\.")) {
            number = number * 256 + Integer.parseInt(part);
        }
        return number;
    }
}
