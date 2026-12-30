package com.jk.explore.aws.eventbridge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NewsTest {

    @Test
    void aFireSaysWhereAndHowHigh() {
        assertEquals(new News("fire", "{\"address\": \"Mill Lane 4\", \"floor\": 3}"), News.fire("Mill Lane 4", 3));
    }

    @Test
    void aWeddingSaysWho() {
        assertEquals("{\"couple\": \"Ida and Max\"}", News.wedding("Ida and Max").detail());
    }
}
