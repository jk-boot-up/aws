package com.jk.explore.aws.ecs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.testcontainers.containers.ContainerLaunchException;
import software.amazon.awssdk.services.ecs.EcsClient;
import software.amazon.awssdk.services.ecs.model.Service;
import software.amazon.awssdk.services.ecs.model.TaskDefinition;

/**
 * This class plays the part of ECS that looks after a service. The stand-in for AWS keeps the plan, but starts nothing.
 * So the depot reads the plan, compares it with what is really running, and starts and stops real containers.
 */
final class Depot implements AutoCloseable {

    private static final int GIVE_UP_AFTER = 3;     // Also the smallest number at which the real one gives up.

    private final EcsClient plans;
    private final String town;
    private final String service;
    private final List<Plough> ploughs = new ArrayList<>();
    private String lastGoodSheet;
    private int failures;
    private int fewest;
    private int most;

    Depot(EcsClient plans, String town, String service) {
        this.plans = plans;
        this.town = town;
        this.service = service;
    }

    /** What is wanted, and what is there? The real ECS asks itself this all the time. Returns the last words of ploughs that were called back. */
    List<String> compare() {
        ploughs.removeIf(plough -> !plough.isRunning());
        fewest = Integer.MAX_VALUE;
        most = 0;
        failures = 0;
        Service plan = plans.describeServices(s -> s.cluster(town).services(service)).services().getFirst();
        List<String> lastWords = new ArrayList<>();
        try {
            follow(plan.taskDefinition(), plan.desiredCount(), lastWords);
            lastGoodSheet = plan.taskDefinition();
        } catch (ContainerLaunchException broken) {
            plans.updateService(s -> s.cluster(town).service(service).taskDefinition(lastGoodSheet));
            follow(lastGoodSheet, plan.desiredCount(), lastWords);
        }
        return lastWords;
    }

    /** First a new one goes out, and only then an old one comes home. So there are never too few. */
    private void follow(String sheetName, int wanted, List<String> lastWords) {
        TaskDefinition sheet = plans.describeTaskDefinition(d -> d.taskDefinition(sheetName)).taskDefinition();
        ploughs.sort(Comparator.comparing((Plough plough) -> plough.page() == sheet.revision()));
        boolean replacing = ploughs.size() >= wanted;
        while (onTheRoadWith(sheet.revision()) < wanted) {
            send(sheet);
            if (replacing) {
                count();
                callBack(lastWords);
            }
        }
        while (ploughs.size() > wanted) {
            callBack(lastWords);
        }
        count();
    }

    private void send(TaskDefinition sheet) {
        while (true) {
            Plough plough = new Plough(sheet);
            try {
                plough.start();
                ploughs.add(plough);
                return;
            } catch (ContainerLaunchException broken) {
                plough.stop();
                failures++;
                if (failures == GIVE_UP_AFTER) {
                    throw broken;
                }
            }
        }
    }

    private void callBack(List<String> lastWords) {
        lastWords.add(ploughs.removeFirst().callBack());
        count();
    }

    private void count() {
        fewest = Math.min(fewest, ploughs.size());
        most = Math.max(most, ploughs.size());
    }

    void accident() {
        ploughs.getFirst().accident();
    }

    long onTheRoad() {
        return ploughs.stream().filter(Plough::isRunning).count();
    }

    long onTheRoadWith(int page) {
        return ploughs.stream().filter(plough -> plough.isRunning() && plough.page() == page).count();
    }

    int fewest() {
        return fewest;
    }

    int most() {
        return most;
    }

    int failures() {
        return failures;
    }

    @Override
    public void close() {
        ploughs.forEach(Plough::stop);
    }
}
