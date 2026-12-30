package com.jk.explore.aws.loadbalancers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/** The customers. They only know the door. */
final class Customers implements AutoCloseable {

    private final HttpClient http = HttpClient.newHttpClient();
    private final int port;
    private volatile String lastSlip;

    Customers(int port) {
        this.port = port;
    }

    /** Comes in without a slip of paper, and says who served. */
    String visit(String wish) {
        return visit(wish, null);
    }

    String visit(String wish, String slip) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + wish)).timeout(Duration.ofSeconds(20));
        if (slip != null) {
            request.header("Cookie", slip);
        }
        try {
            HttpResponse<String> answer = http.send(request.build(), BodyHandlers.ofString());
            lastSlip = answer.headers().firstValue("Set-Cookie").orElse(null);
            return answer.body();
        } catch (IOException broken) {
            throw new UncheckedIOException(broken);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(stopped);
        }
    }

    String lastSlip() {
        return lastSlip;
    }

    @Override
    public void close() {
        http.close();
    }
}
