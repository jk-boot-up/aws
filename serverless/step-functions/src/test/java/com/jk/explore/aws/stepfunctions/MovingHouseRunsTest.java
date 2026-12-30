package com.jk.explore.aws.stepfunctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The whole story must print exactly the golden output. Needs Docker. Ports, ids and times are never printed. */
@Tag("integration")
class MovingHouseRunsTest {

    @Test
    void theStoryMatchesTheGoldenFile() throws Exception {
        assertEquals(Files.readString(Path.of("docs", "expected-output.txt")), MovingHouse.run());
    }
}
