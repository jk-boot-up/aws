package com.jk.explore.aws.iam;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.AccessKey;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.Credentials;

/** A day at a zoo, where not everybody may open every door. */
public final class Zoo {

    private static final Region HERE = Region.EU_WEST_1;
    private static final String OFFICE = "little-zoo-office";

    private final Story story = new Story();
    private final LocalCloud cloud;
    private final IamClient iam;
    private final S3Client owner;

    private Zoo(LocalCloud cloud) {
        this.cloud = cloud;
        iam = cloud.client(IamClient.builder(), Region.AWS_GLOBAL);
        owner = cloud.client(S3Client.builder(), HERE);
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud()) {
            return new Zoo(cloud).day();
        }
    }

    private String day() throws Exception {
        owner.createBucket(b -> b.bucket(OFFICE).createBucketConfiguration(c -> c.locationConstraint(HERE.id())));
        for (String paper : new String[] {"feeding/lions", "feeding/penguins", "medicine/lions", "safe/lion-key"}) {
            owner.putObject(p -> p.bucket(OFFICE).key(paper), RequestBody.fromString("about " + paper));
        }

        story.moment("A NEW KEEPER");
        AccessKey miasKey = hire("mia");
        S3Client mia = as(keys(miasKey));
        cloud.checkPermissions(true);
        story.say("Mia works here since today, she reads the feeding plan of the lions: " + reads(mia, "feeding/lions"));

        story.moment("A NOTE THAT OPENS A DOOR");
        allow("mia", Policy.allow("s3:GetObject", papers("feeding/*")));
        story.say("the lions' plan:     " + reads(mia, "feeding/lions"));
        story.say("the penguins' plan:  " + reads(mia, "feeding/penguins"));
        story.say("the medicine:        " + reads(mia, "medicine/lions"));
        story.say("changing a plan:     " + writes(mia, "feeding/lions"));

        story.moment("ONE NOTE FOR ALL KEEPERS");
        cloud.checkPermissions(false);
        iam.createGroup(g -> g.groupName("keepers"));
        iam.putGroupPolicy(p -> p.groupName("keepers").policyName("plans")
                .policyDocument(Policy.allow("s3:GetObject", papers("feeding/*"))));
        S3Client ben = as(keys(hire("ben")));
        iam.addUserToGroup(a -> a.groupName("keepers").userName("ben"));
        cloud.checkPermissions(true);
        story.say("Ben has no note of his own, but he is a keeper: " + reads(ben, "feeding/lions"));

        story.moment("NO MEANS NO");
        cloud.checkPermissions(false);
        S3Client boss = as(keys(hire("olga")));
        iam.putUserPolicy(p -> p.userName("olga").policyName("everything").policyDocument(Policy.allow("s3:*", papers("*"))));
        iam.putUserPolicy(p -> p.userName("olga").policyName("not-the-safe").policyDocument(Policy.deny("s3:*", papers("safe/*"))));
        cloud.checkPermissions(true);
        story.say("Olga may do everything, the medicine: " + reads(boss, "medicine/lions"));
        story.say("but one note says no, the key of the lions: " + reads(boss, "safe/lion-key"));

        story.moment("A COAT FOR ONE AFTERNOON");
        cloud.checkPermissions(false);
        String vet = iam.createRole(r -> r.roleName("vet").assumeRolePolicyDocument(Policy.mayWear("arn:aws:iam::123456789012:user/mia")))
                .role().arn();
        iam.putRolePolicy(p -> p.roleName("vet").policyName("medicine").policyDocument(Policy.allow("s3:GetObject", papers("medicine/*"))));
        iam.putUserPolicy(p -> p.userName("mia").policyName("may-be-vet").policyDocument(Policy.allow("sts:AssumeRole", vet)));
        cloud.checkPermissions(true);
        try (StsClient desk = cloud.client(StsClient.builder(), HERE, keys(miasKey))) {
            Credentials coat = desk.assumeRole(a -> a.roleArn(vet).roleSessionName("mia").durationSeconds(900)).credentials();
            AwsCredentials inTheCoat = AwsSessionCredentials.create(coat.accessKeyId(), coat.secretAccessKey(), coat.sessionToken());
            S3Client miaAsVet = as(inTheCoat);
            story.say("Mia puts on the vet's coat, the medicine: " + reads(miaAsVet, "medicine/lions"));
            story.say("in the coat she is no keeper, the lions' plan: " + reads(miaAsVet, "feeding/lions"));
            try (StsClient mirror = cloud.client(StsClient.builder(), HERE, inTheCoat)) {
                String name = mirror.getCallerIdentity().arn();
                story.say("who is that? " + name.substring(name.lastIndexOf(':') + 1));
            }
        }

        story.moment("A LOST KEY");
        cloud.checkPermissions(false);
        iam.deleteAccessKey(d -> d.userName("mia").accessKeyId(miasKey.accessKeyId()));
        AccessKey fresh = iam.createAccessKey(k -> k.userName("mia")).accessKey();
        cloud.checkPermissions(true);
        story.say("somebody finds Mia's old key: " + reads(mia, "feeding/lions"));
        story.say("Mia has a new one:            " + reads(as(keys(fresh)), "feeding/lions"));
        return story.text();
    }

    private AccessKey hire(String name) {
        iam.createUser(u -> u.userName(name));
        return iam.createAccessKey(k -> k.userName(name)).accessKey();
    }

    private void allow(String name, String note) throws Exception {
        cloud.checkPermissions(false);
        iam.putUserPolicy(p -> p.userName(name).policyName("plans").policyDocument(note));
        cloud.checkPermissions(true);
    }

    private S3Client as(AwsCredentials keys) {
        return cloud.client(S3Client.builder(), HERE, keys);
    }

    private static AwsCredentials keys(AccessKey key) {
        return AwsBasicCredentials.create(key.accessKeyId(), key.secretAccessKey());
    }

    private static String papers(String which) {
        return "arn:aws:s3:::" + OFFICE + "/" + which;
    }

    private static String reads(S3Client who, String paper) {
        return tries(() -> who.getObjectAsBytes(g -> g.bucket(OFFICE).key(paper)));
    }

    private static String writes(S3Client who, String paper) {
        return tries(() -> who.putObject(p -> p.bucket(OFFICE).key(paper), RequestBody.fromString("cake for everybody")));
    }

    /** The answer in plain words. Anything other than a missing permission or a dead key is a mistake in this program. */
    private static String tries(Runnable something) {
        try {
            something.run();
            return "yes";
        } catch (AwsServiceException refused) {
            return switch (refused.awsErrorDetails().errorCode()) {
                case "AccessDenied" -> "no, not allowed";
                case "InvalidAccessKeyId" -> "no, nobody knows this key";
                default -> throw refused;
            };
        }
    }
}
