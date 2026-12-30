package com.jk.explore.aws.apigateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RoutesTest {

    private final Routes routes = new Routes(List.of("GET /smith/{name}", "GET /smith/prices", "GET /bread"));

    @Test
    void aGapIsFilled() {
        assertEquals(Map.of("name", "Ada"), routes.find("GET", "/smith/Ada").orElseThrow().pathParameters());
    }

    @Test
    void fixedWordsComeBeforeGaps() {
        assertEquals("GET /smith/prices", routes.find("GET", "/smith/prices").orElseThrow().routeKey());
    }

    @Test
    void theMethodBelongsToTheRoute() {
        assertTrue(routes.find("POST", "/bread").isEmpty());
        assertTrue(routes.find("GET", "/dragon").isEmpty());
        assertTrue(routes.find("GET", "/bread/white").isEmpty());
    }
}
