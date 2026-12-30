package com.jk.explore.aws.loadbalancers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetDescription;

/** A barber: a small web server of its own, which only this computer can reach. */
final class Barber implements AutoCloseable {

    private final String name;
    private final String address;
    private final HttpServer server;
    private final ExecutorService hands = Executors.newCachedThreadPool();
    private final CountDownLatch busy = new CountDownLatch(1);
    private final CountDownLatch finished = new CountDownLatch(1);
    private volatile boolean well = true;
    private volatile boolean slow;

    /** The address is the one in the plan. Really, all barbers are on this computer, each with a port of their own. */
    Barber(String name, String address) throws IOException {
        this.name = name;
        this.address = address;
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::serve);
        server.createContext("/are-you-well", exchange -> answer(exchange, well ? 200 : 503, well ? "fine" : "not today"));
        server.setExecutor(hands);
        server.start();
    }

    private void serve(HttpExchange exchange) throws IOException {
        if (slow) {
            busy.countDown();
            await(finished);
        }
        answer(exchange, 200, name);
    }

    private static void answer(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        try (exchange) {
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
    }

    TargetDescription target() {
        return TargetDescription.builder().id(address).port(80).build();
    }

    String address() {
        return address;
    }

    int port() {
        return server.getAddress().getPort();
    }

    void feels(boolean well) {
        this.well = well;
    }

    void worksSlowly() {
        slow = true;
    }

    void waitUntilBusy() {
        await(busy);
    }

    void finish() {
        finished.countDown();
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        finish();
        server.stop(0);
        hands.shutdownNow();
    }
}
