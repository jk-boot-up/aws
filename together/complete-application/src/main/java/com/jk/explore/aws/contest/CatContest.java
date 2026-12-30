package com.jk.explore.aws.contest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.testcontainers.containers.Network;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.retries.api.BackoffStrategy;
import software.amazon.awssdk.services.cloudformation.CloudFormationClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.AccessKey;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Event;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** A photo contest for cats. Pictures arrive at any time of the day, and nobody sits there waiting for them. */
public final class CatContest {

    static final Region HERE = Region.EU_WEST_1;
    private static final BackoffStrategy EVERY_SECOND = BackoffStrategy.fixedDelayWithoutJitter(Duration.ofSeconds(1));
    private static final String PHOTOS = "cat-contest-photos";
    private static final String ENTRIES = "cat-contest-entries";

    private final Story story = new Story();
    private final S3Client photos;
    private final DynamoDbClient entries;
    private final PostRoom post;

    private CatContest(S3Client photos, DynamoDbClient entries, PostRoom post) {
        this.photos = photos;
        this.entries = entries;
        this.post = post;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (Network network = Network.newNetwork();
                LocalCloud cloud = new LocalCloud(network);
                CloudFormationClient builders = cloud.client(CloudFormationClient.builder(), HERE);
                IamClient people = cloud.client(IamClient.builder(), Region.AWS_GLOBAL);
                S3Client photos = cloud.client(S3Client.builder().forcePathStyle(true), HERE);
                DynamoDbClient entries = cloud.client(DynamoDbClient.builder(), HERE);
                SqsClient letterboxes = cloud.client(SqsClient.builder(), HERE)) {
            builders.createStack(s -> s.stackName("cat-contest").templateBody(file("contest.yaml")));
            builders.waiter().waitUntilStackCreateComplete(s -> s.stackName("cat-contest"), w -> w.backoffStrategyV2(EVERY_SECOND));
            connect(photos, letterboxes);
            AwsCredentials reception = reception(people);
            try (LambdaRuntime function = new LambdaRuntime(network, reception)) {
                PostRoom post = new PostRoom(letterboxes, function);
                CatContest contest = new CatContest(photos, entries, post);
                contest.story.moment("ONE PLAN FOR EVERYTHING");
                List<String> parts = builders.listStackResources(s -> s.stackName("cat-contest")).stackResourceSummaries().stream()
                        .map(part -> part.logicalResourceId()).filter(name -> !name.isEmpty()).sorted().toList();     // The stand-in lists permissions without a name.
                contest.story.say("built from one file: " + String.join(", ", parts));
                contest.story.say("letters waiting: " + post.waiting() + ", cats in the contest: " + contest.cats().size());
                contest.tell();
                try (S3Client asReception = cloud.client(S3Client.builder().forcePathStyle(true), HERE, reception)) {
                    contest.permissions(cloud, asReception);
                }
                return contest.story.text();
            }
        }
    }

    /** The plan says that S3 writes a letter for every picture. AWS reads that line, but the stand-in skips it. So it is said once more here. */
    private static void connect(S3Client photos, SqsClient letterboxes) {
        String box = letterboxes.getQueueUrl(q -> q.queueName("cat-contest-arrivals")).queueUrl();
        String address = letterboxes.getQueueAttributes(a -> a.queueUrl(box).attributeNames(QueueAttributeName.QUEUE_ARN)).attributes()
                .get(QueueAttributeName.QUEUE_ARN);
        photos.putBucketNotificationConfiguration(n -> n.bucket(PHOTOS)
                .notificationConfiguration(c -> c.queueConfigurations(q -> q.queueArn(address).events(Event.S3_OBJECT_CREATED))));
    }

    private void tell() throws Exception {
        story.moment("A CAT ARRIVES");
        send("in/ada/my cat Minka.jpg", "CAT Minka, asleep in a flower pot");
        story.say("Ada puts a picture into the bucket, and goes away");
        story.say("a letter lies in the letterbox: " + post.waiting());
        post.work();
        story.say("the reception woke up, and wrote down: " + cats());
        story.say("the jury has heard of it: " + post.news());

        story.moment("MANY AT ONCE");
        send("in/ben/Tiger.jpg", "CAT Tiger, in a box that is too small");
        send("in/cleo/Snow.jpg", "CAT Snow, not found in the snow");
        send("in/dan/Pepper.jpg", "CAT Pepper, on the keyboard");
        story.say("three pictures in one minute, nobody has to wait, letters: " + post.waiting());
        post.work();
        story.say("a little later, cats in the contest: " + cats().size() + ", letters: " + post.waiting());
        post.news();

        story.moment("THE SAME LETTER TWICE");
        post.deliverAgain();
        post.work();
        story.say("the last letter came once more, cats in the contest: " + cats().size());
        story.say("the jury was told again: " + !post.news().isEmpty());

        story.moment("THAT IS NOT A CAT");
        send("in/emil/shopping.txt", "two loaves of bread");
        send("in/fay/Mia.jpg", "CAT Mia, looking at a goldfish");
        post.work();
        story.say("Emil has sent his shopping list, tries: " + post.triesOfTheLastFailure());
        story.say("now it lies in the box for difficult cases: " + post.difficultCases());
        story.say("Fay came after him, and did not have to wait for it: " + cats().contains("Mia"));
    }

    private void permissions(LocalCloud cloud, S3Client asReception) throws Exception {
        story.moment("NO MORE THAN NECESSARY");
        cloud.checkPermissions(true);
        try {
            story.say("the reception reads a picture:   " + may(() -> asReception.getObjectAsBytes(g -> g.bucket(PHOTOS).key("in/fay/Mia.jpg"))));
            story.say("the reception deletes a picture: " + may(() -> asReception.deleteObject(d -> d.bucket(PHOTOS).key("in/fay/Mia.jpg"))));
        } finally {
            cloud.checkPermissions(false);
        }
        story.moment("THE LIST FOR THE JURY");
        entries.scan(s -> s.tableName(ENTRIES)).items().stream().map(cat -> cat.get("name").s() + ", sent by " + cat.get("owner").s()).sorted()
                .forEach(line -> story.say("- " + line));
    }

    private static String may(Runnable attempt) {
        try {
            attempt.run();
            return "allowed";
        } catch (S3Exception refused) {
            return refused.statusCode() == 403 ? "refused" : refused.getMessage();
        }
    }

    private void send(String name, String picture) {
        photos.putObject(p -> p.bucket(PHOTOS).key(name), RequestBody.fromString(picture));
    }

    private List<String> cats() {
        return entries.scan(s -> s.tableName(ENTRIES)).items().stream().map(cat -> cat.get("name").s()).sorted().collect(Collectors.toList());
    }

    /** The reception may do exactly what it needs. At AWS this would be a role, and nobody would ever see a key. */
    private static AwsCredentials reception(IamClient people) {
        people.createUser(u -> u.userName("reception"));
        people.putUserPolicy(p -> p.userName("reception").policyName("only-what-it-needs").policyDocument(file("reception-policy.json")));
        AccessKey key = people.createAccessKey(k -> k.userName("reception")).accessKey();
        return AwsBasicCredentials.create(key.accessKeyId(), key.secretAccessKey());
    }

    private static String file(String name) {
        try (InputStream file = CatContest.class.getResourceAsStream("/" + name)) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException missing) {
            throw new java.io.UncheckedIOException(missing);
        }
    }
}
