package com.jk.explore.aws.privatebuckets;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.ObjectLockMode;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

/** An inventor keeps drawings in a rented vault, and wants only some of them to be seen. */
public final class Inventor {

    private static final Region HERE = Region.EU_WEST_1;
    private static final String VAULT = "inventor-vault";

    private final Story story = new Story();
    private final LocalCloud cloud;
    private final S3Client s3;

    private Inventor(LocalCloud cloud) {
        this.cloud = cloud;
        s3 = cloud.client(S3Client.builder(), HERE);
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud()) {
            return new Inventor(cloud).tell();
        }
    }

    private String tell() throws Exception {
        s3.createBucket(b -> b.bucket(VAULT).objectLockEnabledForBucket(true)
                .createBucketConfiguration(c -> c.locationConstraint(HERE.id())));
        s3.putObject(p -> p.bucket(VAULT).key("drawings/flying-bicycle"), RequestBody.fromString("wings, pedals, a bell"));
        s3.putObject(p -> p.bucket(VAULT).key("leaflets/flying-bicycle"), RequestBody.fromString("soon in your town!"));

        story.moment("CLOSED FROM THE START");
        story.say("a stranger asks for the drawing: " + stranger("drawings/flying-bicycle"));
        story.say("a stranger asks for the leaflet: " + stranger("leaflets/flying-bicycle"));

        story.moment("A WINDOW FOR ONE SHELF");
        s3.putBucketPolicy(p -> p.bucket(VAULT).policy(BucketPolicy.everybodyMayRead(VAULT, "leaflets/*")));
        story.say("a note on the vault: everybody may read the leaflets");
        story.say("a stranger asks for the leaflet: " + stranger("leaflets/flying-bicycle"));
        story.say("a stranger asks for the drawing: " + stranger("drawings/flying-bicycle"));

        story.moment("THE WINDOW THAT WAS TOO WIDE");
        String careless = BucketPolicy.everybodyMayRead(VAULT, "*");
        s3.putBucketPolicy(p -> p.bucket(VAULT).policy(careless));
        story.say("one star too many in the note, a stranger asks for the drawing: " + stranger("drawings/flying-bicycle"));
        story.say("our own check, before a note is hung up: " + (BucketPolicy.opensEverything(careless, VAULT) ? "stop, this opens everything" : "fine"));
        s3.deleteBucketPolicy(d -> d.bucket(VAULT));
        story.say("the note is taken down, a stranger asks again: " + stranger("drawings/flying-bicycle"));

        story.moment("A LOCK ON EVERY DRAWER");
        try (KmsClient kms = cloud.client(KmsClient.builder(), HERE)) {
            String key = kms.createKey(k -> k.description("drawings")).keyMetadata().arn();
            s3.putObject(p -> p.bucket(VAULT).key("drawings/umbrella-for-two").serverSideEncryption(ServerSideEncryption.AWS_KMS)
                    .ssekmsKeyId(key), RequestBody.fromString("two handles"));
            HeadObjectResponse label = s3.headObject(h -> h.bucket(VAULT).key("drawings/umbrella-for-two"));
            story.say("the label says: locked with our own key: " + key.equals(label.ssekmsKeyId()));
        }

        story.moment("NOT EVEN THE INVENTOR");
        String version = s3.putObject(p -> p.bucket(VAULT).key("contracts/bicycle-factory")
                .objectLockMode(ObjectLockMode.COMPLIANCE).objectLockRetainUntilDate(Instant.now().plus(1, ChronoUnit.DAYS)),
                RequestBody.fromString("signed by both")).versionId();
        story.say("the contract has to be kept, throwing it away for good: " + throwAway("contracts/bicycle-factory", version));
        s3.deleteObject(d -> d.bucket(VAULT).key("contracts/bicycle-factory"));
        story.say("hiding it is possible, and it is still there: "
                + s3.getObjectAsBytes(g -> g.bucket(VAULT).key("contracts/bicycle-factory").versionId(version)).asUtf8String());
        return story.text();
    }

    /** Somebody without any key: an ordinary web request, as from a browser. */
    private String stranger(String what) throws IOException, InterruptedException {
        try (HttpClient browser = HttpClient.newHttpClient()) {
            var answer = browser.send(HttpRequest.newBuilder(cloud.address().resolve("/" + VAULT + "/" + what)).build(), BodyHandlers.ofString());
            return switch (answer.statusCode()) {
                case 200 -> "'" + answer.body() + "'";
                case 403 -> "no";
                default -> throw new IllegalStateException(answer.statusCode() + " " + answer.body());
            };
        }
    }

    private String throwAway(String what, String version) {
        try {
            s3.deleteObject(d -> d.bucket(VAULT).key(what).versionId(version));
            return "done";
        } catch (AwsServiceException refused) {
            return "refused, " + refused.awsErrorDetails().errorCode();
        }
    }
}
