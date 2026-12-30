package com.jk.explore.aws.elasticache;

import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import redis.clients.jedis.RedisClient;

/**
 * Two real Valkey servers, one for writing and a copy for reading. This class also plays the part of ElastiCache: when the
 * front one is gone, it makes the copy the new front one.
 */
final class Boards implements AutoCloseable {

    private static final String IMAGE = "valkey/valkey:9.2.2-alpine";
    private static final int PORT = 6379;
    private static final int MEGABYTES = 48;

    private final GenericContainer<?> firstServer;
    private final GenericContainer<?> secondServer;
    private RedisClient front;
    private RedisClient back;

    Boards(Network network) {
        firstServer = Servers.local(IMAGE, MEGABYTES, network, "board-one", PORT)
                .withCommand("valkey-server", "--save", "", "--appendonly", "no", "--repl-diskless-sync-delay", "0", "--repl-backlog-size", "1mb")
                .waitingFor(Wait.forLogMessage(".*Ready to accept connections.*", 1));
        firstServer.start();
        secondServer = Servers.local(IMAGE, MEGABYTES, network, "board-two", PORT)
                .withCommand("valkey-server", "--save", "", "--appendonly", "no", "--replicaof", "board-one", String.valueOf(PORT))
                .waitingFor(Wait.forLogMessage(".*Finished with success.*", 1));
        secondServer.start();
        front = client(firstServer);
        back = client(secondServer);
    }

    private static RedisClient client(GenericContainer<?> server) {
        return RedisClient.create("127.0.0.1", server.getMappedPort(PORT));
    }

    /** The one for writing (the primary endpoint). */
    RedisClient front() {
        return front;
    }

    /** The one for reading (the reader endpoint). */
    RedisClient back() {
        return back;
    }

    void waitUntilCopied() throws InterruptedException {
        front.set("copied until here", String.valueOf(System.nanoTime()));
        for (int i = 0; i < 200 && !front.get("copied until here").equals(back.get("copied until here")); i++) {
            Thread.sleep(25);
        }
    }

    /** Room for some megabytes of notes, and the rule that ElastiCache uses if you do not choose another one. */
    void makeSmall() {
        front.configSet(Map.of("maxmemory", "16mb", "maxmemory-policy", "volatile-lru"));
    }

    void makeBig() {
        front.configSet("maxmemory", "0");
    }

    /** The copy loses its connection, and does not get it back: the front one suddenly wants a password. */
    void lineIsCut() {
        inside(firstServer, "CONFIG", "SET", "requirepass", "cut");
        inside(firstServer, "-a", "cut", "CLIENT", "KILL", "TYPE", "replica");
    }

    void frontFallsDown() {
        front.close();
        firstServer.stop();
    }

    void backBecomesFront() {
        inside(secondServer, "REPLICAOF", "NO", "ONE");
        front = back;
    }

    private static void inside(GenericContainer<?> server, String... command) {
        String[] all = new String[command.length + 1];
        all[0] = "valkey-cli";
        System.arraycopy(command, 0, all, 1, command.length);
        try {
            server.execInContainer(all);
        } catch (java.io.IOException broken) {
            throw new java.io.UncheckedIOException(broken);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(stopped);
        }
    }

    @Override
    public void close() {
        back.close();
        firstServer.stop();
        secondServer.stop();
    }
}
