package com.jk.explore.aws.secrets;

import java.util.List;
import java.util.Map;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

/**
 * Changes a secret in the way Secrets Manager expects it: prepare the new one, let the door learn it, try it out, and only
 * then move the label. At AWS, a Lambda function with exactly these steps is called at a time you choose.
 */
final class Rotation {

    static final String SECRET = "club/door";
    static final String CURRENT = "AWSCURRENT";
    static final String PREVIOUS = "AWSPREVIOUS";
    static final String PENDING = "AWSPENDING";

    private final SecretsManagerClient safe;

    Rotation(SecretsManagerClient safe) {
        this.safe = safe;
    }

    void prepare(String password) {
        safe.putSecretValue(p -> p.secretId(SECRET).secretString(password).versionStages(PENDING));
    }

    void finish() {
        Map<String, List<String>> labels = safe.describeSecret(d -> d.secretId(SECRET)).versionIdsToStages();
        safe.updateSecretVersionStage(u -> u.secretId(SECRET).versionStage(CURRENT)
                .moveToVersionId(with(PENDING, labels)).removeFromVersionId(with(CURRENT, labels)));
    }

    String read(String label) {
        return safe.getSecretValue(g -> g.secretId(SECRET).versionStage(label)).secretString();
    }

    private static String with(String label, Map<String, List<String>> labels) {
        return labels.entrySet().stream().filter(version -> version.getValue().contains(label)).findFirst().orElseThrow().getKey();
    }
}
