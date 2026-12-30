package com.jk.explore.aws.contest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/** The note with permissions is a file too, and can be read without asking anybody. */
class PlanTest {

    @Test
    void theReceptionMayNeverDoEverything() throws Exception {
        JsonNode note = new ObjectMapper().readTree(PlanTest.class.getResourceAsStream("/reception-policy.json"));
        assertTrue(note.get("Statement").size() > 0);
        for (JsonNode line : note.get("Statement")) {
            assertFalse(line.get("Action").asText().contains("*"), line.toString());
            assertFalse(line.get("Resource").asText().equals("*"), line.toString());
        }
    }
}
