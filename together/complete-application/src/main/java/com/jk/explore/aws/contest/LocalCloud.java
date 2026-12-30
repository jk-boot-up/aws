package com.jk.explore.aws.contest;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.awscore.client.builder.AwsSyncClientBuilder;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;

/**
 * A stand-in for AWS in Docker (Moto). Only this computer can reach it, and it is removed after the run.
 *
 * <p>Every client gets its address, its region and made-up keys from here. So the program never looks for the AWS settings
 * of the person who starts it, and cannot reach a real account by accident.
 */
final class LocalCloud implements AutoCloseable {

    static final AwsCredentials OWNER = AwsBasicCredentials.create("local", "local");

    private static final int PORT = 5000;
    private static final long MEMORY = 300L * 1024 * 1024;

    private final GenericContainer<?> server = new GenericContainer<>(DockerImageName.parse("motoserver/moto:5.2.7"))
            .withExposedPorts(PORT)
            .withEnv("INITIAL_NO_AUTH_ACTION_COUNT", String.valueOf(Integer.MAX_VALUE))
            .withCreateContainerCmdModifier(command -> command.getHostConfig()
                    .withMemory(MEMORY)
                    .withMemorySwap(MEMORY)
                    .withPortBindings(new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(PORT))))
            .waitingFor(Wait.forHttp("/moto-api/").forPort(PORT));

    /** The function is in the same network, and finds the stand-in under the name "cloud". */
    LocalCloud(Network network) {
        server.withNetwork(network).withNetworkAliases("cloud").start();
    }

    URI address() {
        return URI.create("http://127.0.0.1:" + server.getMappedPort(PORT));
    }

    /** A client for the owner of the account, who may do everything. */
    <B extends AwsClientBuilder<B, C> & AwsSyncClientBuilder<B, C>, C> C client(B builder, Region region) {
        return client(builder, region, OWNER);
    }

    /** A client for somebody with these keys. */
    <B extends AwsClientBuilder<B, C> & AwsSyncClientBuilder<B, C>, C> C client(B builder, Region region, AwsCredentials keys) {
        return builder.endpointOverride(address())
                .region(region)
                .credentialsProvider(StaticCredentialsProvider.create(keys))
                .httpClient(UrlConnectionHttpClient.create())
                .build();
    }

    /**
     * From now on, the stand-in checks who is asking and what they may do, or it stops doing so. The real AWS always checks.
     * Here the owner has made-up keys, so the checks are off while the owner prepares something.
     */
    void checkPermissions(boolean on) throws IOException, InterruptedException {
        String freeRequests = on ? "0" : String.valueOf(Integer.MAX_VALUE);
        try (HttpClient http = HttpClient.newHttpClient()) {
            http.send(HttpRequest.newBuilder(address().resolve("/moto-api/reset-auth"))
                    .header("Content-Type", "text/plain").POST(BodyPublishers.ofString(freeRequests)).build(), BodyHandlers.discarding());
        }
    }

    @Override
    public void close() {
        server.stop();
    }
}
