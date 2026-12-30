package com.jk.explore.aws.apigateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

/** The visitors. They send ordinary web requests, and know nothing about the castle but its address. */
final class Road implements AutoCloseable {

    private final HttpClient http = HttpClient.newHttpClient();
    private final int port;

    Road(int port) {
        this.port = port;
    }

    String ask(String method, String path) {
        return ask(method, path, null);
    }

    String ask(String method, String path, String pass) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).method(method, BodyPublishers.noBody());
        if (pass != null) {
            request.header("Authorization", pass);
        }
        try {
            HttpResponse<String> answer = http.send(request.build(), BodyHandlers.ofString());
            return answer.statusCode() + " " + answer.body();
        } catch (IOException broken) {
            throw new UncheckedIOException(broken);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(stopped);
        }
    }

    @Override
    public void close() {
        http.close();
    }
}
