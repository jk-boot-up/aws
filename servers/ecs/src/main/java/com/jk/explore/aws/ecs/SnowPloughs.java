package com.jk.explore.aws.ecs;

import java.util.List;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ecs.EcsClient;
import software.amazon.awssdk.services.ecs.model.Compatibility;
import software.amazon.awssdk.services.ecs.model.ContainerDefinition;
import software.amazon.awssdk.services.ecs.model.LaunchType;
import software.amazon.awssdk.services.ecs.model.NetworkMode;
import software.amazon.awssdk.services.ecs.model.TaskDefinition;

/** A small town in the mountains. As long as it snows, three ploughs have to be on the road, whatever happens. */
public final class SnowPloughs {

    private static final String TOWN = "town";
    private static final String SERVICE = "ploughs";
    private static final String DRIVES = "trap 'echo back in the garage; exit 0' TERM; echo on the road; while true; do sleep 0.2; done";

    private SnowPloughs() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        try (LocalCloud cloud = new LocalCloud();
                EcsClient plans = cloud.client(EcsClient.builder(), Region.EU_WEST_1);
                Ec2Client land = cloud.client(Ec2Client.builder(), Region.EU_WEST_1);
                Depot depot = new Depot(plans, TOWN, SERVICE)) {
            plans.createCluster(c -> c.clusterName(TOWN));

            story.moment("ONE SHEET FOR EVERY PLOUGH");
            TaskDefinition sheet = sheet(plans, DRIVES);
            story.say("the sheet '" + sheet.family() + "', page " + sheet.revision() + ", says: which machine, how much fuel, what to do");
            story.say("processor: " + sheet.cpu() + " of 1024, memory: " + sheet.memory() + " MB, ploughs on the road: " + depot.onTheRoad());

            story.moment("THREE PLOUGHS, ALWAYS");
            String field = land.describeSubnets(s -> { }).subnets().getFirst().subnetId();
            plans.createService(s -> s.cluster(TOWN).serviceName(SERVICE).taskDefinition(sheet.taskDefinitionArn()).desiredCount(3)
                    .launchType(LaunchType.FARGATE).networkConfiguration(n -> n.awsvpcConfiguration(v -> v.subnets(field))));
            depot.compare();
            story.say("wanted: 3, the depot sends them out, on the road: " + depot.onTheRoad());

            story.moment("ONE SLIDES INTO THE DITCH");
            depot.accident();
            story.say("on the road: " + depot.onTheRoad());
            depot.compare();
            story.say("the depot compares again, on the road: " + depot.onTheRoad());

            story.moment("BETTER SALT, WITHOUT A BREAK");
            useSheet(plans, sheet(plans, DRIVES.replace("on the road", "on the road with better salt")));
            depot.compare();
            story.say("page 2 of the sheet, on the road with page 2: " + depot.onTheRoadWith(2) + ", with page 1: " + depot.onTheRoadWith(1));
            Room room = new Room(100, 200);
            story.say("allowed are " + room.atLeast(3) + " to " + room.atMost(3) + ", the fewest at any moment: " + depot.fewest() + ", the most: " + depot.most());

            story.moment("SALT THAT RUINS THE ENGINE");
            useSheet(plans, sheet(plans, "echo the engine is broken; exit 1"));
            depot.compare();
            story.say("page 3, ploughs that did not get out of the garage: " + depot.failures());
            story.say("the depot goes back by itself, on the road with page 2: " + depot.onTheRoadWith(2) + ", fewest at any moment: " + depot.fewest());

            story.moment("THE STORM IS OVER");
            plans.updateService(s -> s.cluster(TOWN).service(SERVICE).desiredCount(1));
            List<String> lastWords = depot.compare();
            story.say("wanted: 1, on the road: " + depot.onTheRoad());
            story.say("last words of the two others: " + lastWords);
        }
        return story.text();
    }

    /** A new sheet never changes the old one. It is a new page (revision) of it. */
    private static TaskDefinition sheet(EcsClient plans, String whatToDo) {
        return plans.registerTaskDefinition(t -> t.family("plough").cpu("256").memory("512").networkMode(NetworkMode.AWSVPC)
                .requiresCompatibilities(Compatibility.FARGATE).containerDefinitions(ContainerDefinition.builder().name("plough")
                        .image("busybox:1.37.0").command("sh", "-c", whatToDo).essential(true).build())).taskDefinition();
    }

    private static void useSheet(EcsClient plans, TaskDefinition sheet) {
        plans.updateService(s -> s.cluster(TOWN).service(SERVICE).taskDefinition(sheet.taskDefinitionArn()));
    }
}
