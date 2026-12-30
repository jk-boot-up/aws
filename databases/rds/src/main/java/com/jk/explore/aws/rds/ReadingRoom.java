package com.jk.explore.aws.rds;

import java.sql.SQLException;
import org.testcontainers.containers.Network;

/** A read replica. */
final class ReadingRoom extends Book {

    ReadingRoom(Network network, String name, String original) {
        super(network, name, original);
    }

    /** At AWS nobody presses a button for this. It happens by itself, when there is a lot to copy. */
    void copyingStops() throws SQLException {
        write("SELECT pg_wal_replay_pause()");
        waitFor("SELECT pg_get_wal_replay_pause_state()", "paused");
    }

    void copyingGoesOn(int until) throws SQLException {
        write("SELECT pg_wal_replay_resume()");
        waitFor("SELECT count(*) FROM marriages", String.valueOf(until));
    }
}
