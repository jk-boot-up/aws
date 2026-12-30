package com.jk.explore.aws.ecs;

import java.time.Duration;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.services.ecs.model.ContainerDefinition;
import software.amazon.awssdk.services.ecs.model.TaskDefinition;

/** One plough: a real container, started as the sheet says. It gets much less memory than the sheet allows, because it needs hardly any. */
final class Plough extends GenericContainer<Plough> {

    private static final long MEMORY = 16L * 1024 * 1024;

    private final int page;

    Plough(TaskDefinition sheet) {
        super(DockerImageName.parse(what(sheet).image()));
        page = sheet.revision();
        withCommand(what(sheet).command().toArray(String[]::new));
        withCreateContainerCmdModifier(command -> command.getHostConfig().withMemory(MEMORY).withMemorySwap(MEMORY));
        waitingFor(Wait.forLogMessage(".*on the road.*", 1).withStartupTimeout(Duration.ofSeconds(3)));
    }

    private static ContainerDefinition what(TaskDefinition sheet) {
        return sheet.containerDefinitions().getFirst();
    }

    int page() {
        return page;
    }

    /** Off the road from one moment to the next, with no time for anything. */
    void accident() {
        getDockerClient().killContainerCmd(getContainerId()).exec();
        while (isRunning()) {
            Thread.onSpinWait();
        }
    }

    /** First it is asked politely, and gets time to finish. */
    String callBack() {
        getDockerClient().stopContainerCmd(getContainerId()).withTimeout(10).exec();
        String said = getLogs().strip();
        stop();
        return said.substring(said.lastIndexOf('\n') + 1);
    }
}
