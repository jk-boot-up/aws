package com.jk.explore.aws.elasticache;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BigBookTest {

    @Test
    void itCountsHowOftenItIsOpened() {
        BigBook book = new BigBook();
        book.look("feeding of the penguins");
        book.look("feeding of the penguins");
        assertEquals(2, book.opened());
    }

    @Test
    void itAlwaysKnowsTheNewestAnswer() {
        BigBook book = new BigBook();
        book.change("feeding of the penguins", "at four");
        assertEquals("at four", book.look("feeding of the penguins"));
        assertEquals("nobody knows", book.look("the age of the owl"));
    }
}
