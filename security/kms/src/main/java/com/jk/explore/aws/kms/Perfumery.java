package com.jk.explore.aws.kms;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.AccessKey;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DataKeySpec;
import software.amazon.awssdk.services.kms.model.DisabledException;
import software.amazon.awssdk.services.kms.model.GenerateDataKeyResponse;
import software.amazon.awssdk.services.kms.model.InvalidCiphertextException;
import software.amazon.awssdk.services.kms.model.KmsException;

/** A small perfumery. Its formulas are worth more than the shop, and the master key lies in the vault of a bank. */
public final class Perfumery {

    private static final Region HERE = Region.EU_WEST_1;
    private static final String KEY = "alias/perfumery";

    private final Story story = new Story();
    private final LocalCloud cloud;
    private final KmsClient bank;

    private Perfumery(LocalCloud cloud, KmsClient bank) {
        this.cloud = cloud;
        this.bank = bank;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud(); KmsClient bank = cloud.client(KmsClient.builder(), HERE)) {
            return new Perfumery(cloud, bank).tell();
        }
    }

    private String tell() throws Exception {
        String key = bank.createKey(k -> k.description("master key of the perfumery")).keyMetadata().keyId();
        bank.createAlias(a -> a.aliasName(KEY).targetKeyId(key));

        story.moment("A KEY THAT NEVER LEAVES THE BANK");
        SdkBytes formula = SdkBytes.fromUtf8String("rose 3, cedar 1, a secret");
        SdkBytes box = bank.encrypt(e -> e.keyId(KEY).plaintext(formula)).ciphertextBlob();
        story.say("the bank locks a note, can it still be read in the box: " + contains(box, "rose"));
        story.say("the bank opens it again: " + bank.decrypt(d -> d.ciphertextBlob(box)).plaintext().asUtf8String());

        story.moment("A BOOK IS TOO BIG FOR THE COUNTER");
        byte[] book = "lavender 2, amber 1. ".repeat(500).getBytes(StandardCharsets.UTF_8);
        story.say("a book of " + book.length + " letters, the bank takes it: " + bankTakes(book));
        GenerateDataKeyResponse small = bank.generateDataKey(g -> g.keyId(KEY).keySpec(DataKeySpec.AES_256));
        Chest chest = Chest.lock(book, small.plaintext().asByteArray(), small.ciphertextBlob());
        story.say("so the bank gives out a small key, twice: once open, once locked");
        story.say("the book is locked at home, and the locked small key is kept beside it");
        byte[] opened = chest.open(bank.decrypt(d -> d.ciphertextBlob(chest.lockedKey())).plaintext().asByteArray());
        story.say("the bank unlocks the small key, the book is back: " + java.util.Arrays.equals(book, opened));

        story.moment("A LABEL THAT MUST BE RIGHT");
        Map<String, String> winter = Map.of("perfume", "winter");
        SdkBytes labelled = bank.encrypt(e -> e.keyId(KEY).plaintext(formula).encryptionContext(winter)).ciphertextBlob();
        story.say("opened with the label 'winter': " + opens(labelled, winter));
        story.say("opened with the label 'summer': " + opens(labelled, Map.of("perfume", "summer")));
        story.say("one single letter of the box changed: " + opens(damaged(labelled), winter));

        story.moment("THE APPRENTICE");
        apprentice(box, formula);

        story.moment("A NEW LOCK, AND THE OLD BOXES");
        bank.rotateKeyOnDemand(r -> r.keyId(key));
        story.say("the bank has renewed the master key: " + bank.listKeyRotations(r -> r.keyId(key)).rotations().size() + " time");
        story.say("the box from before still opens: " + opens(box, Map.of()));

        story.moment("CLOSED, BUT NOT THROWN AWAY");
        bank.disableKey(d -> d.keyId(key));
        story.say("the master key is switched off, the box opens: " + opens(box, Map.of()));
        bank.enableKey(e -> e.keyId(key));
        story.say("switched on again: " + opens(box, Map.of()));
        bank.scheduleKeyDeletion(s -> s.keyId(key).pendingWindowInDays(7));
        story.say("the shop wants to throw it away, the bank waits a week first: "
                + bank.describeKey(d -> d.keyId(key)).keyMetadata().keyStateAsString());
        bank.cancelKeyDeletion(c -> c.keyId(key));
        story.say("somebody remembers the boxes in the cellar, and calls it off: "
                + bank.describeKey(d -> d.keyId(key)).keyMetadata().keyStateAsString());
        return story.text();
    }

    /** May lock, and may not open. The stand-in really checks that. */
    private void apprentice(SdkBytes box, SdkBytes formula) throws Exception {
        try (IamClient people = cloud.client(IamClient.builder(), Region.AWS_GLOBAL)) {
            people.createUser(u -> u.userName("apprentice"));
            people.putUserPolicy(p -> p.userName("apprentice").policyName("may-lock").policyDocument("""
                    {"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Action": "kms:Encrypt", "Resource": "*"}]}"""));
            AccessKey keys = people.createAccessKey(k -> k.userName("apprentice")).accessKey();
            AwsCredentials apprentice = AwsBasicCredentials.create(keys.accessKeyId(), keys.secretAccessKey());
            try (KmsClient counter = cloud.client(KmsClient.builder(), HERE, apprentice)) {
                cloud.checkPermissions(true);
                story.say("the apprentice locks a formula: " + may(() -> counter.encrypt(e -> e.keyId(KEY).plaintext(formula))));
                story.say("the apprentice opens a box:     " + may(() -> counter.decrypt(d -> d.ciphertextBlob(box))));
            } finally {
                cloud.checkPermissions(false);
            }
        }
    }

    private static String may(Runnable attempt) {
        try {
            attempt.run();
            return "allowed";
        } catch (KmsException refused) {
            return refused.statusCode() == 403 ? "refused" : refused.getMessage();
        }
    }

    private String opens(SdkBytes box, Map<String, String> label) {
        try {
            bank.decrypt(d -> d.ciphertextBlob(box).encryptionContext(label));
            return "yes";
        } catch (InvalidCiphertextException wrong) {
            return "no";
        } catch (DisabledException off) {
            return "no, the key is switched off";
        }
    }

    private boolean bankTakes(byte[] text) {
        try {
            bank.encrypt(e -> e.keyId(KEY).plaintext(SdkBytes.fromByteArray(text)));
            return true;
        } catch (KmsException tooBig) {
            return false;
        }
    }

    private static SdkBytes damaged(SdkBytes box) {
        byte[] bytes = box.asByteArray();
        bytes[bytes.length - 1] ^= 1;
        return SdkBytes.fromByteArray(bytes);
    }

    private static boolean contains(SdkBytes box, String word) {
        return new String(box.asByteArray(), StandardCharsets.ISO_8859_1).contains(word);
    }
}
