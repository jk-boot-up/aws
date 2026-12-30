package com.jk.explore.aws.cognito;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.time.Instant;
import java.util.Base64;

/**
 * Checks wristbands without asking the reception. It only needs the public key, which everybody may have.
 * It is written out here so that you can see every step. In a real program, take a library for it.
 */
final class Turnstile {

    private final JsonNode keys;
    private final String issuer;
    private final String app;

    Turnstile(String publicKeys, String issuer, String app) throws JsonProcessingException {
        this.keys = new ObjectMapper().readTree(publicKeys).get("keys");
        this.issuer = issuer;
        this.app = app;
    }

    String check(String token, Instant now) {
        Wristband band = Wristband.read(token);
        JsonNode says = band.says();
        if (!stampIsReal(token, band)) {
            return "forged";
        }
        if (!says.path("iss").asText().equals(issuer) || !says.path("client_id").asText().equals(app)
                || !says.path("token_use").asText().equals("access")) {
            return "from somewhere else";
        }
        return now.getEpochSecond() < says.path("exp").asLong() ? "come in" : "expired";
    }

    String checkGroup(String token, String group, Instant now) {
        String answer = check(token, now);
        if (!answer.equals("come in")) {
            return answer;
        }
        for (JsonNode one : Wristband.read(token).says().path("cognito:groups")) {
            if (one.asText().equals(group)) {
                return "come in";
            }
        }
        return "only for " + group;
    }

    /** The method is fixed here, and never taken from the token: otherwise a forger could choose it. */
    private boolean stampIsReal(String token, Wristband band) {
        try {
            JsonNode head = new ObjectMapper().readTree(Base64.getUrlDecoder().decode(band.head()));
            Signature stamp = Signature.getInstance("SHA256withRSA");
            stamp.initVerify(key(head.path("kid").asText()));
            stamp.update(token.substring(0, token.lastIndexOf('.')).getBytes(StandardCharsets.US_ASCII));
            return stamp.verify(Base64.getUrlDecoder().decode(band.signature()));
        } catch (GeneralSecurityException | java.io.IOException unreadable) {
            return false;
        }
    }

    private PublicKey key(String id) throws GeneralSecurityException {
        for (JsonNode key : keys) {
            if (key.path("kid").asText().equals(id)) {
                return KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(number(key, "n"), number(key, "e")));
            }
        }
        throw new GeneralSecurityException("no such key: " + id);
    }

    private static BigInteger number(JsonNode key, String name) {
        return new BigInteger(1, Base64.getUrlDecoder().decode(key.path(name).asText()));
    }
}
