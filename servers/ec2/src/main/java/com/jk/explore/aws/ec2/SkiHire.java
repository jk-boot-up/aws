package com.jk.explore.aws.ec2;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.autoscaling.AutoScalingClient;
import software.amazon.awssdk.services.autoscaling.model.AutoScalingGroup;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.Image;
import software.amazon.awssdk.services.ec2.model.Instance;
import software.amazon.awssdk.services.ec2.model.InstanceType;
import software.amazon.awssdk.services.ec2.model.InstanceTypeInfo;

/** A ski hire in the mountains. On quiet days two counters are enough, and when the first snow falls, they are not. */
public final class SkiHire {

    private static final String COUNTERS = "counters";
    private static final int[] GUESTS = {40, 60, 180, 420, 480, 300, 120, 40};

    private final Story story = new Story();
    private final Ec2Client halls;
    private final AutoScalingClient manager;

    private SkiHire(Ec2Client halls, AutoScalingClient manager) {
        this.halls = halls;
        this.manager = manager;
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        try (LocalCloud cloud = new LocalCloud();
                Ec2Client halls = cloud.client(Ec2Client.builder(), Region.EU_WEST_1);
                AutoScalingClient manager = cloud.client(AutoScalingClient.builder(), Region.EU_WEST_1)) {
            return new SkiHire(halls, manager).tell();
        }
    }

    private String tell() {
        String picture = halls.describeImages(i -> i.owners("amazon")).images().stream().map(Image::imageId).sorted().findFirst().orElseThrow();

        story.moment("A COUNTER BY THE HOUR");
        List.of(InstanceType.T3_MICRO, InstanceType.T3_LARGE, InstanceType.R7_G_XLARGE).forEach(size -> {
            InstanceTypeInfo info = halls.describeInstanceTypes(t -> t.instanceTypes(size)).instanceTypes().getFirst();
            story.say(size + ": " + info.vCpuInfo().defaultVCpus() + " processors, " + info.memoryInfo().sizeInMiB() / 1024 + " GB of memory");
        });
        String counter = halls.runInstances(r -> r.imageId(picture).instanceType(InstanceType.T3_MICRO).minCount(1).maxCount(1))
                .instances().getFirst().instanceId();
        String address = look(counter).privateIpAddress();
        story.say("a small one is ordered, it is: " + look(counter).state().nameAsString());

        story.moment("CLOSED FOR THE NIGHT");
        halls.stopInstances(s -> s.instanceIds(counter));
        story.say("in the evening: " + look(counter).state().nameAsString() + ", the disk is still there: " + !look(counter).blockDeviceMappings().isEmpty());
        halls.modifyInstanceAttribute(m -> m.instanceId(counter).instanceType(type -> type.value(InstanceType.T3_LARGE.toString())));
        halls.startInstances(s -> s.instanceIds(counter));
        story.say("in the morning: " + look(counter).state().nameAsString() + ", now as " + look(counter).instanceType()
                + ", the same inner address: " + look(counter).privateIpAddress().equals(address));
        halls.terminateInstances(t -> t.instanceIds(counter));
        story.say("given back for good: " + look(counter).state().nameAsString());

        story.moment("ONE SHEET FOR ALL COUNTERS");
        halls.createLaunchTemplate(t -> t.launchTemplateName("counter-sheet")
                .launchTemplateData(d -> d.imageId(picture).instanceType(InstanceType.T3_MICRO)));
        manager.createAutoScalingGroup(g -> g.autoScalingGroupName(COUNTERS).minSize(2).maxSize(6).desiredCapacity(2)
                .availabilityZones("eu-west-1a", "eu-west-1b")
                .launchTemplate(t -> t.launchTemplateName("counter-sheet").version("$Latest")));
        story.say("at least two, at most six, now open: " + open().size());

        story.moment("A COUNTER BREAKS DOWN");
        Set<String> before = open();
        String broken = before.stream().sorted().findFirst().orElseThrow();
        halls.terminateInstances(t -> t.instanceIds(broken));
        Set<String> after = open();
        Set<String> fresh = new HashSet<>(after);
        fresh.removeAll(before);
        story.say("one is gone, open again: " + after.size() + ", of these new: " + fresh.size());

        story.moment("THE FIRST SNOW");
        Thermostat thermostat = new Thermostat(60, 2, 6);
        int counterHours = 0;
        for (int hour = 0; hour < GUESTS.length; hour++) {
            int now = open().size();
            int each = GUESTS[hour] / now;
            int wanted = thermostat.wanted(now, each);
            manager.setDesiredCapacity(d -> d.autoScalingGroupName(COUNTERS).desiredCapacity(wanted));
            counterHours += open().size();
            story.say("%2d:00  %3d guests, %3d for each of %d counters -> %d".formatted(9 + hour, GUESTS[hour], each, now, open().size()));
        }

        story.moment("WHAT THE DAY COSTS");
        story.say("counter hours with the manager: " + counterHours);
        story.say("six counters, open all day:     " + 6 * GUESTS.length);
        story.say("two counters, open all day:     " + 2 * GUESTS.length + ", and at noon " + GUESTS[4] / 2 + " guests at each of them");
        return story.text();
    }

    private Instance look(String counter) {
        return halls.describeInstances(d -> d.instanceIds(counter)).reservations().getFirst().instances().getFirst();
    }

    private Set<String> open() {
        AutoScalingGroup group = manager.describeAutoScalingGroups(g -> g.autoScalingGroupNames(COUNTERS)).autoScalingGroups().getFirst();
        return group.instances().stream().map(i -> i.instanceId()).collect(Collectors.toSet());
    }
}
