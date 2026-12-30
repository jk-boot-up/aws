package com.jk.explore.aws.regions;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.AvailabilityZone;
import software.amazon.awssdk.services.ec2.model.Instance;
import software.amazon.awssdk.services.ec2.model.InstanceStateName;
import software.amazon.awssdk.services.ec2.model.InstanceType;
import software.amazon.awssdk.services.ec2.model.Tag;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sqs.SqsClient;

/** A flower nursery with greenhouses in Ireland, and customers in Japan. */
public final class FlowerNursery {

    private static final Region IRELAND = Region.EU_WEST_1;
    private static final Region TOKYO = Region.AP_NORTHEAST_1;

    private FlowerNursery() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        try (LocalCloud cloud = new LocalCloud();
                Ec2Client greenhouses = cloud.client(Ec2Client.builder(), IRELAND);
                SqsClient ordersIreland = cloud.client(SqsClient.builder(), IRELAND);
                SqsClient ordersTokyo = cloud.client(SqsClient.builder(), TOKYO);
                S3Client seedsIreland = cloud.client(S3Client.builder(), IRELAND);
                S3Client seedsTokyo = cloud.client(S3Client.builder(), TOKYO)) {

            story.moment("GREENHOUSES IN ONE VALLEY");
            List<String> zones = greenhouses.describeAvailabilityZones().availabilityZones().stream()
                    .map(AvailabilityZone::zoneName).sorted().toList();
            story.say("the valley '" + IRELAND.id() + "' has greenhouses: " + zones);

            story.moment("A STORM");
            String image = greenhouses.describeImages(i -> i.owners("amazon")).images().getFirst().imageId();
            zones.forEach(zone -> plant(greenhouses, image, zone, "roses"));
            zones.forEach(zone -> plant(greenhouses, image, zone, "roses"));
            zones.forEach(zone -> plant(greenhouses, image, zones.getFirst(), "tulips"));
            zones.forEach(zone -> plant(greenhouses, image, zones.getFirst(), "tulips"));
            story.say("tables with roses:  " + growing(greenhouses, "roses"));
            story.say("tables with tulips: " + growing(greenhouses, "tulips"));
            lightsOut(greenhouses, zones.getFirst());
            story.say("the lights go out in " + zones.getFirst());
            story.say("roses left:  " + total(growing(greenhouses, "roses")) + " of 6");
            story.say("tulips left: " + total(growing(greenhouses, "tulips")) + " of 6");

            story.moment("THE NEXT VALLEY KNOWS NOTHING");
            ordersIreland.createQueue(q -> q.queueName("orders"));
            story.say("a box for orders is put up in Ireland, boxes there: " + ordersIreland.listQueues().queueUrls().size());
            story.say("boxes in Tokyo: " + ordersTokyo.listQueues().queueUrls().size());

            story.moment("ONE NAME IN THE WHOLE WORLD");
            bucket(seedsIreland, IRELAND, "little-nursery-seeds");
            story.say("the seed store 'little-nursery-seeds' opens in Ireland");
            story.say("the same name again in Tokyo: " + (bucket(seedsTokyo, TOKYO, "little-nursery-seeds") ? "fine" : "refused, the name is taken"));

            story.moment("A COPY FAR AWAY");
            bucket(seedsTokyo, TOKYO, "little-nursery-seeds-tokyo");
            seedsIreland.putObject(p -> p.bucket("little-nursery-seeds").key("rose-1907"), RequestBody.fromString("the seeds of an old rose"));
            seedsTokyo.copyObject(c -> c.sourceBucket("little-nursery-seeds").sourceKey("rose-1907")
                    .destinationBucket("little-nursery-seeds-tokyo").destinationKey("rose-1907"));
            seedsIreland.deleteObject(d -> d.bucket("little-nursery-seeds").key("rose-1907"));
            story.say("the old rose is lost in Ireland, in Tokyo there are still: "
                    + seedsTokyo.getObjectAsBytes(g -> g.bucket("little-nursery-seeds-tokyo").key("rose-1907")).asUtf8String());

            story.moment("THE WAY TO THE CUSTOMER");
            story.say("a question from Tokyo to Ireland and back takes at least " + Distance.roundTripMillis(9600) + " ms");
            story.say("within Tokyo: at least " + Distance.roundTripMillis(30) + " ms");
            story.say("a page that asks 20 times, one after the other: at least " + 20 * Distance.roundTripMillis(9600) + " ms");
        }
        return story.text();
    }

    private static void plant(Ec2Client greenhouses, String image, String zone, String flower) {
        greenhouses.runInstances(r -> r.imageId(image).instanceType(InstanceType.T3_MICRO).minCount(1).maxCount(1)
                .placement(p -> p.availabilityZone(zone))
                .tagSpecifications(t -> t.resourceType("instance").tags(Tag.builder().key("flower").value(flower).build())));
    }

    /** This program is the storm: it switches off everything in one zone. Neither the stand-in nor AWS offers a storm. */
    private static void lightsOut(Ec2Client greenhouses, String zone) {
        List<String> there = servers(greenhouses).stream()
                .filter(i -> i.placement().availabilityZone().equals(zone)).map(Instance::instanceId).toList();
        greenhouses.terminateInstances(t -> t.instanceIds(there));
    }

    private static Map<String, Long> growing(Ec2Client greenhouses, String flower) {
        Map<String, Long> result = new TreeMap<>();
        servers(greenhouses).stream()
                .filter(i -> i.state().name() == InstanceStateName.RUNNING && i.tags().stream().anyMatch(t -> t.value().equals(flower)))
                .forEach(i -> result.merge(i.placement().availabilityZone(), 1L, Long::sum));
        return result;
    }

    private static long total(Map<String, Long> tables) {
        return tables.values().stream().mapToLong(Long::longValue).sum();
    }

    private static List<Instance> servers(Ec2Client greenhouses) {
        return greenhouses.describeInstances().reservations().stream().flatMap(r -> r.instances().stream()).toList();
    }

    private static boolean bucket(S3Client seeds, Region region, String name) {
        try {
            seeds.createBucket(b -> b.bucket(name).createBucketConfiguration(c -> c.locationConstraint(region.id())));
            return true;
        } catch (AwsServiceException taken) {
            if (taken.statusCode() == 409) {
                return false;
            }
            throw taken;
        }
    }
}
