package com.jk.explore.aws.lambda;

import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Path;
import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * One running copy of the function, in the image that Amazon publishes for Lambda. The small program in front of it, the
 * Runtime Interface Emulator, is in that image too. Only this computer can reach it, and it is removed after the run.
 */
final class LambdaRuntime implements AutoCloseable {

    private static final int PORT = 8080;
    private static final long MEMORY = 256L * 1024 * 1024;
    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient http = HttpClient.newHttpClient();
    private final GenericContainer<?> server;

    LambdaRuntime(int timeoutSeconds) throws URISyntaxException {
        server = new GenericContainer<>(DockerImageName.parse("public.ecr.aws/lambda/java:25"))
                .withExposedPorts(PORT)
                .withCopyFileToContainer(MountableFile.forHostPath(whereIs(Porter.class)), "/var/task")
                .withCopyFileToContainer(MountableFile.forHostPath(whereIs(RequestHandler.class)), "/var/task/lib/aws-lambda-java-core.jar")
                .withEnv("AWS_LAMBDA_FUNCTION_TIMEOUT", String.valueOf(timeoutSeconds))
                .withEnv("AWS_LAMBDA_FUNCTION_MEMORY_SIZE", "256")
                .withCommand(Porter.class.getName() + "::handleRequest")
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(MEMORY)
                        .withMemorySwap(MEMORY)
                        .withPortBindings(new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(PORT))))
                .waitingFor(Wait.forListeningPort());
        server.start();
    }

    /** Rings the bell, and waits for what the porter says. */
    JsonNode ring(String guest, String wish) throws IOException, InterruptedException {
        return JSON.readTree(call(guest, wish));
    }

    /** Whether Lambda stopped the function, because it needed longer than it may. */
    boolean takesTooLong(String guest, String wish) throws IOException, InterruptedException {
        return call(guest, wish).contains("Task timed out");
    }

    private String call(String guest, String wish) throws IOException, InterruptedException {
        String bell = JSON.writeValueAsString(Map.of("guest", guest, "wish", wish));
        URI function = URI.create("http://127.0.0.1:" + server.getMappedPort(PORT) + "/2015-03-31/functions/function/invocations");
        return http.send(HttpRequest.newBuilder(function).POST(BodyPublishers.ofString(bell)).build(), BodyHandlers.ofString()).body();
    }

    /** The folder or the jar file that a class was loaded from. */
    private static Path whereIs(Class<?> type) throws URISyntaxException {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    @Override
    public void close() {
        http.close();
        server.stop();
    }
}
