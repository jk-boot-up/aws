package com.jk.explore.aws.cognito;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** A token (JWT), taken apart: a head, the text, and a signature. Reading it needs no key at all. */
record Wristband(String head, String text, String signature) {

    private static final ObjectMapper JSON = new ObjectMapper();

    static Wristband read(String token) {
        String[] parts = token.split("\\.");
        return new Wristband(parts[0], new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8), parts[2]);
    }

    JsonNode says() {
        try {
            return JSON.readTree(text);
        } catch (JsonProcessingException unreadable) {
            throw new IllegalArgumentException("this is not a wristband", unreadable);
        }
    }

    String name() {
        return says().path("username").asText();
    }

    /** The same wristband with other words on it, and the old signature. */
    String with(String before, String after) {
        String changed = says().toString().replace(before, after);
        return head + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(changed.getBytes(StandardCharsets.UTF_8)) + "." + signature;
    }
}
