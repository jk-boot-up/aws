package com.jk.explore.aws.elasticache;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.utility.DockerImageName;

/** Throwaway servers in Docker. Only this computer can reach them, and they are removed after the run. */
final class Servers {

    private Servers() {
    }

    /** A container with a memory limit, whose port is published on 127.0.0.1 only, on a free port number. */
    static GenericContainer<?> local(String image, int megabytes, Network network, String name, int port) {
        return new GenericContainer<>(DockerImageName.parse(image))
                .withNetwork(network)
                .withNetworkAliases(name)
                .withExposedPorts(port)
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(megabytes * 1024L * 1024L)
                        .withMemorySwap(megabytes * 1024L * 1024L)
                        .withPortBindings(new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(port))));
    }
}
