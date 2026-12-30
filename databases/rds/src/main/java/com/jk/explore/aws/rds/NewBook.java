package com.jk.explore.aws.rds;

import java.util.List;
import org.testcontainers.containers.Network;

/** A server of its own, made from a snapshot. */
final class NewBook extends Book {

    NewBook(Network network) {
        super(network, "new-book");
    }

    List<String> couplesOf(int year) {
        return read("SELECT couple FROM marriages WHERE year = " + year + " ORDER BY couple");
    }
}
