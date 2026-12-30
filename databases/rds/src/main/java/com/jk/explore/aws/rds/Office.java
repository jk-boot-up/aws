package com.jk.explore.aws.rds;

import java.sql.SQLException;
import org.testcontainers.containers.Network;

/**
 * This class plays the part of RDS: it adds a second clerk, notices the fire, and moves the address. The databases are real.
 * The program always speaks to "the office", and never has to know which of the two books that is at the moment.
 */
final class Office implements AutoCloseable {

    private final Network network;
    private Book first;
    private Book second;

    Office(Network network) {
        this.network = network;
        first = new Book(network, "house-one");
    }

    /** A standby in another zone (Multi-AZ). From now on, nothing counts as written until it is there as well. */
    void addSecondClerk() throws SQLException {
        second = new Book(network, "house_two", "house-one");
        first.write("ALTER SYSTEM SET synchronous_standby_names = 'house_two'");
        first.write("SELECT pg_reload_conf()");
        first.waitFor("SELECT sync_state FROM pg_stat_replication", "sync");
    }

    String secondClerkIs() {
        return first.read("SELECT sync_state FROM pg_stat_replication").getFirst();
    }

    void fire() {
        first.burn();
    }

    void secondClerkTakesOver() throws SQLException {
        second.write("SELECT pg_promote()");
        first.close();
        first = second;
        second = null;
        first.waitFor("SELECT pg_is_in_recovery()::text", "false");
    }

    /** A copy that is only read. Nobody waits for it, so it can be a little behind. */
    ReadingRoom openReadingRoom() {
        return new ReadingRoom(network, "reading_room", "house_two");
    }

    void write(String sql) throws SQLException {
        first.write(sql);
    }

    int count() {
        return first.count();
    }

    boolean contains(String couple) {
        return first.read("SELECT couple FROM marriages").contains(couple);
    }

    /** Everything that is in the book now (a snapshot). */
    String photograph() {
        return first.inside("pg_dump", "-U", "postgres", "--inserts", "--no-owner", "postgres");
    }

    /** Never writes into the old book. A photograph always becomes a new one. */
    NewBook fromPhotograph(String photograph) throws SQLException {
        NewBook book = new NewBook(network);
        book.write(photograph.lines().filter(line -> !line.startsWith("\\") && !line.startsWith("--") && !line.startsWith("SET ")
                && !line.startsWith("SELECT ")).collect(java.util.stream.Collectors.joining("\n")));
        return book;
    }

    @Override
    public void close() {
        first.close();
        if (second != null) {
            second.close();
        }
    }
}
