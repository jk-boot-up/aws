package com.jk.explore.aws.stepfunctions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

/** The plan is only a file. Whether it hangs together can be checked without running it. */
class PlanTest {

    private final JsonNode plan;

    PlanTest() throws Exception {
        plan = new ObjectMapper().readTree(MovingHouse.plan("http://doorbell"));
    }

    @Test
    void everyArrowLeadsToAStepThatExists() {
        JsonNode states = plan.get("States");
        assertTrue(states.has(plan.get("StartAt").asText()));
        states.findValuesAsText("Default").forEach(name -> assertTrue(states.has(name), name));
        StreamSupport.stream(states.spliterator(), false).filter(s -> s.has("Next"))
                .forEach(s -> assertTrue(states.has(s.get("Next").asText()), s.get("Next").asText()));
    }

    @Test
    void theLiftHasASecondChanceAndAPlanB() {
        JsonNode lift = plan.at("/States/Use the lift");
        assertEquals(2, lift.at("/Retry/0/MaxAttempts").asInt());
        assertEquals("Take the stairs", lift.at("/Catch/0/Next").asText());
    }

    @Test
    void theDoorbellIsFilledIn() {
        assertEquals("http://doorbell", plan.at("/States/Ask for a signature/Parameters/QueueUrl").asText());
    }
}
