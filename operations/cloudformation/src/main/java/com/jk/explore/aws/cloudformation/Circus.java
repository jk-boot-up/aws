package com.jk.explore.aws.cloudformation;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.retries.api.BackoffStrategy;
import software.amazon.awssdk.services.cloudformation.CloudFormationClient;
import software.amazon.awssdk.services.cloudformation.model.CloudFormationException;
import software.amazon.awssdk.services.cloudformation.model.Parameter;
import software.amazon.awssdk.services.cloudformation.model.ResourceChange;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** A travelling circus. In every town it is built in the same way, from one plan, and in the end nothing is left behind. */
public final class Circus {

    private static final Region HERE = Region.EU_WEST_1;

    private final Story story = new Story();
    private static final BackoffStrategy EVERY_SECOND = BackoffStrategy.fixedDelayWithoutJitter(Duration.ofSeconds(1));

    private final CloudFormationClient builders;
    private final SqsClient queues;
    private final DynamoDbClient lists;
    private final S3Client photos;

    private Circus(CloudFormationClient builders, SqsClient queues, DynamoDbClient lists, S3Client photos) {
        this.builders = builders;
        this.queues = queues;
        this.lists = lists;
        this.photos = photos;
    }

    public static void main(String[] args) throws IOException {
        System.out.print(run());
    }

    public static String run() throws IOException {
        try (LocalCloud cloud = new LocalCloud();
                CloudFormationClient builders = cloud.client(CloudFormationClient.builder(), HERE);
                SqsClient queues = cloud.client(SqsClient.builder(), HERE);
                DynamoDbClient lists = cloud.client(DynamoDbClient.builder(), HERE);
                S3Client photos = cloud.client(S3Client.builder().forcePathStyle(true), HERE)) {
            return new Circus(builders, queues, lists, photos).tell();
        }
    }

    private String tell() throws IOException {
        String plan = plan("circus.yaml");

        story.moment("ONE PLAN FOR EVERY TOWN");
        build("riverton", plan);
        build("hillford", plan);
        inventory("riverton");
        inventory("hillford");
        story.say("the address of the ticket line, told by the plan itself: ends with " + output("riverton", "TicketLine"));

        story.moment("SOMETHING IS MISSING IN THE ORDER");
        try {
            builders.createStack(s -> s.stackName("nowhere").templateBody(plan));
            story.say("built");
        } catch (CloudFormationException refused) {
            story.say("somebody forgets to name the town: refused, before anything was built");
        }

        story.moment("FIRST LOOK, THEN BUILD");
        String better = plan("circus-with-loudspeaker.yaml");
        builders.createChangeSet(c -> c.stackName("riverton").changeSetName("loudspeaker").templateBody(better).parameters(town("riverton")));
        builders.describeChangeSet(c -> c.stackName("riverton").changeSetName("loudspeaker")).changes().stream()
                .map(change -> change.resourceChange()).sorted(java.util.Comparator.comparing(ResourceChange::logicalResourceId))
                .forEach(change -> story.say("- " + change.actionAsString() + " " + change.logicalResourceId()));
        story.say("nothing has happened yet, a ticket is held for: " + holdSeconds("riverton") + " seconds");

        story.moment("ONLY WHAT IS DIFFERENT");
        builders.executeChangeSet(c -> c.stackName("riverton").changeSetName("loudspeaker"));
        builders.waiter().waitUntilStackUpdateComplete(s -> s.stackName("riverton"), w -> w.backoffStrategyV2(EVERY_SECOND));
        inventory("riverton");
        story.say("a ticket is held for: " + holdSeconds("riverton") + " seconds, in hillford still: " + holdSeconds("hillford"));

        story.moment("THE CIRCUS MOVES ON");
        photos.putObject(p -> p.bucket("hillford-circus-photos").key("elephant.jpg"), RequestBody.fromString("a very good picture"));
        builders.deleteStack(s -> s.stackName("hillford"));
        builders.waiter().waitUntilStackDeleteComplete(s -> s.stackName("hillford"), w -> w.backoffStrategyV2(EVERY_SECOND));
        story.say("one order, and in hillford the ticket lines are gone: " + queues.listQueues(q -> q.queueNamePrefix("hillford")).queueUrls().isEmpty()
                + ", the lists too: " + lists.listTables().tableNames().stream().noneMatch(name -> name.startsWith("hillford")));
        story.say("the photographs were marked 'keep', they are still there: "
                + photos.listObjectsV2(l -> l.bucket("hillford-circus-photos")).contents().getFirst().key());
        return story.text();
    }

    static String plan(String name) throws IOException {
        try (InputStream file = Circus.class.getResourceAsStream("/" + name)) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void build(String town, String plan) {
        builders.createStack(s -> s.stackName(town).templateBody(plan).parameters(town(town)));
        builders.waiter().waitUntilStackCreateComplete(s -> s.stackName(town), w -> w.backoffStrategyV2(EVERY_SECOND));
    }

    private static Parameter town(String town) {
        return Parameter.builder().parameterKey("Town").parameterValue(town).build();
    }

    private void inventory(String town) {
        List<String> things = builders.listStackResources(s -> s.stackName(town)).stackResourceSummaries().stream()
                .map(thing -> thing.logicalResourceId()).sorted().toList();
        story.say(town + ": " + String.join(", ", things));
    }

    private String output(String town, String name) {
        String value = builders.describeStacks(s -> s.stackName(town)).stacks().getFirst().outputs().stream()
                .filter(output -> output.outputKey().equals(name)).findFirst().orElseThrow().outputValue();
        return value.substring(value.lastIndexOf('/'));
    }

    private String holdSeconds(String town) {
        String line = queues.getQueueUrl(q -> q.queueName(town + "-tickets")).queueUrl();
        return queues.getQueueAttributes(a -> a.queueUrl(line).attributeNames(QueueAttributeName.VISIBILITY_TIMEOUT))
                .attributes().get(QueueAttributeName.VISIBILITY_TIMEOUT);
    }
}
