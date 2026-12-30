package com.jk.explore.aws.cloudformation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A plan is only a file. Many mistakes in it can be found without building anything. */
class PlanTest {

    @ParameterizedTest
    @ValueSource(strings = {"circus.yaml", "circus-with-loudspeaker.yaml"})
    void everythingThatIsMentionedExists(String name) throws Exception {
        JsonNode plan = read(name);
        Set<String> known = new HashSet<>();
        plan.get("Resources").fieldNames().forEachRemaining(known::add);
        plan.get("Parameters").fieldNames().forEachRemaining(known::add);
        plan.findValuesAsText("Ref").forEach(mentioned -> assertTrue(known.contains(mentioned), mentioned));
    }

    @ParameterizedTest
    @ValueSource(strings = {"circus.yaml", "circus-with-loudspeaker.yaml"})
    void thePhotographsAreAlwaysKept(String name) throws Exception {
        assertEquals("Retain", read(name).at("/Resources/Photos/DeletionPolicy").asText());
        assertEquals("Retain", read(name).at("/Resources/Photos/UpdateReplacePolicy").asText());
    }

    @Test
    void everyNameContainsTheTown() throws Exception {
        read("circus-with-loudspeaker.yaml").findValuesAsText("Fn::Sub").forEach(text -> assertTrue(text.contains("${Town}"), text));
    }

    private static JsonNode read(String name) throws Exception {
        return new YAMLMapper().readTree(Circus.plan(name));
    }
}
