package com.jk.explore.aws.contest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;
import software.amazon.awssdk.auth.credentials.AwsCredentials;

/** One running copy of the function, in the image that Amazon publishes for Lambda. It can reach the stand-in, and nothing else is told to it. */
final class LambdaRuntime implements AutoCloseable {

    private static final int PORT = 8080;
    private static final long MEMORY = 384L * 1024 * 1024;
    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient http = HttpClient.newHttpClient();
    private final GenericContainer<?> server;

    LambdaRuntime(Network network, AwsCredentials keys) {
        server = new GenericContainer<>(DockerImageName.parse("public.ecr.aws/lambda/java:25"))
                .withNetwork(network)
                .withExposedPorts(PORT)
                .withEnv(Map.of("CLOUD", "http://cloud:5000", "ENTRIES", "cat-contest-entries", "AWS_REGION", CatContest.HERE.id(),
                        "AWS_ACCESS_KEY_ID", keys.accessKeyId(), "AWS_SECRET_ACCESS_KEY", keys.secretAccessKey(),
                        "AWS_LAMBDA_FUNCTION_TIMEOUT", "30", "AWS_LAMBDA_FUNCTION_MEMORY_SIZE", "384"))
                .withCommand(Reception.class.getName() + "::handleRequest")
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(MEMORY)
                        .withMemorySwap(MEMORY)
                        .withPortBindings(new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(PORT))))
                .waitingFor(Wait.forListeningPort());
        for (String part : System.getProperty("java.class.path").split(File.pathSeparator)) {
            Path path = Path.of(part);
            if (Files.isDirectory(path)) {
                server.withCopyFileToContainer(MountableFile.forHostPath(path), "/var/task");
            } else if (!part.contains("testcontainers") && !part.contains("docker-java") && !part.contains("junit")) {
                server.withCopyFileToContainer(MountableFile.forHostPath(path), "/var/task/lib/" + path.getFileName());
            }
        }
        server.start();
    }

    /** Wakes the function with one letter, in the shape in which Lambda hands over letters from SQS. Says whether all went well. */
    boolean wake(String letter) throws IOException, InterruptedException {
        String event = JSON.writeValueAsString(Map.of("Records", List.of(Map.of("eventSource", "aws:sqs", "body", letter))));
        URI function = URI.create("http://127.0.0.1:" + server.getMappedPort(PORT) + "/2015-03-31/functions/function/invocations");
        HttpResponse<String> answer = http.send(HttpRequest.newBuilder(function).POST(BodyPublishers.ofString(event)).build(), BodyHandlers.ofString());
        return answer.body().equals("\"done\"");
    }

    @Override
    public void close() {
        http.close();
        server.stop();
    }
}
