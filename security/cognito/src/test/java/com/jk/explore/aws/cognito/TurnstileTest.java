package com.jk.explore.aws.cognito;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The test plays the reception with a key of its own. */
class TurnstileTest {

    private static final Instant NOW = Instant.ofEpochSecond(1_000);
    private KeyPair keys;
    private Turnstile turnstile;

    @BeforeEach
    void aTurnstileThatKnowsTheStamp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keys = generator.generateKeyPair();
        RSAPublicKey open = (RSAPublicKey) keys.getPublic();
        turnstile = new Turnstile("{\"keys\": [{\"kid\": \"k\", \"n\": \"%s\", \"e\": \"%s\"}]}".formatted(
                base64(open.getModulus().toByteArray()), base64(open.getPublicExponent().toByteArray())), "hall", "app");
    }

    @Test
    void aGoodWristbandIsLetIn() throws Exception {
        assertEquals("come in", turnstile.check(token("mia", "hall", 2_000), NOW));
    }

    @Test
    void anOldOneIsNot() throws Exception {
        assertEquals("expired", turnstile.check(token("mia", "hall", 1_000), NOW));
    }

    @Test
    void anotherHallIsNotThisHall() throws Exception {
        assertEquals("from somewhere else", turnstile.check(token("mia", "pool", 2_000), NOW));
    }

    @Test
    void aChangedNameIsNoticed() throws Exception {
        String token = token("mia", "hall", 2_000);
        assertEquals("forged", turnstile.check(Wristband.read(token).with("mia", "max"), NOW));
    }

    @Test
    void theStoreRoomNeedsTheGroup() throws Exception {
        String token = token("mia", "hall", 2_000);
        assertEquals("come in", turnstile.checkGroup(token, "climbers", NOW));
        assertEquals("only for trainers", turnstile.checkGroup(token, "trainers", NOW));
    }

    private String token(String name, String issuer, long until) throws Exception {
        String text = base64("{\"kid\":\"k\"}".getBytes(StandardCharsets.UTF_8)) + "." + base64(
                "{\"username\":\"%s\",\"iss\":\"%s\",\"client_id\":\"app\",\"token_use\":\"access\",\"exp\":%d,\"cognito:groups\":[\"climbers\"]}"
                        .formatted(name, issuer, until).getBytes(StandardCharsets.UTF_8));
        Signature stamp = Signature.getInstance("SHA256withRSA");
        stamp.initSign(keys.getPrivate());
        stamp.update(text.getBytes(StandardCharsets.US_ASCII));
        return text + "." + base64(stamp.sign());
    }

    private static String base64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
