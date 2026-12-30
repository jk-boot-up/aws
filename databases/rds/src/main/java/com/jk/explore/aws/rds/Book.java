package com.jk.explore.aws.rds;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;

/** One PostgreSQL server, either a new one, or one that starts as a copy of another and then keeps following it. */
class Book implements AutoCloseable {

    private static final String IMAGE = "postgres:18.7-alpine";
    private static final int PORT = 5432;
    private static final int MEGABYTES = 128;
    private static final String SMALL = "-c shared_buffers=16MB -c max_connections=20 -c max_wal_senders=4 -c fsync=off";

    private final GenericContainer<?> server;

    /** An empty book. The rule for replication lets the copies in, and only containers of this run are in the network. */
    Book(Network network, String name) {
        server = Servers.local(IMAGE, MEGABYTES, network, name, PORT)
                .withEnv("POSTGRES_HOST_AUTH_METHOD", "trust")
                .withCommand("sh", "-c", "echo 'echo \"host replication all all trust\" >> \"$PGDATA/pg_hba.conf\"' > /docker-entrypoint-initdb.d/copies.sh"
                        + " && exec docker-entrypoint.sh postgres " + SMALL)
                .waitingFor(Wait.forLogMessage(".*ready to accept connections.*", 2).withStartupTimeout(Duration.ofSeconds(90)));
        server.start();
    }

    /** A copy of another book, which goes on following it. */
    Book(Network network, String name, String original) {
        server = Servers.local(IMAGE, MEGABYTES, network, name, PORT)
                .withCreateContainerCmdModifier(command -> command.withUser("postgres"))
                .withCommand("sh", "-c", "mkdir -p \"$PGDATA\" && chmod 700 \"$PGDATA\" && pg_basebackup -d 'host=" + original
                        + " user=postgres application_name=" + name + "' -D \"$PGDATA\" -R -X stream && exec postgres " + SMALL)
                .waitingFor(Wait.forLogMessage(".*started streaming WAL.*", 1).withStartupTimeout(Duration.ofSeconds(90)));
        server.start();
    }

    void write(String sql) throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    List<String> read(String sql) {
        try (Connection connection = connect(); Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
            List<String> lines = new ArrayList<>();
            while (rows.next()) {
                lines.add(rows.getString(1));
            }
            return lines;
        } catch (SQLException unexpected) {
            throw new IllegalStateException(unexpected);
        }
    }

    int count() {
        return Integer.parseInt(read("SELECT count(*) FROM marriages").getFirst());
    }

    String inside(String... command) {
        try {
            return server.execInContainer(command).getStdout();
        } catch (java.io.IOException broken) {
            throw new java.io.UncheckedIOException(broken);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(stopped);
        }
    }

    /** Gone from one moment to the next, without a chance to finish anything. */
    void burn() {
        server.getDockerClient().killContainerCmd(server.getContainerId()).exec();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:postgresql://127.0.0.1:" + server.getMappedPort(PORT) + "/postgres?user=postgres&connectTimeout=5");
    }

    /** Asks again and again until the answer is the expected one, but not for ever. */
    void waitFor(String sql, String answer) {
        for (int i = 0; i < 200; i++) {
            if (read(sql).equals(List.of(answer))) {
                return;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(stopped);
            }
        }
        throw new IllegalStateException("still not " + answer + ": " + sql);
    }

    @Override
    public void close() {
        server.stop();
    }
}
