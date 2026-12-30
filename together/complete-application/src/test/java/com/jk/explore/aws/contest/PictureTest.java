package com.jk.explore.aws.contest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PictureTest {

    @Test
    void aPlusInTheLetterIsASpace() {
        assertEquals("in/ada/my cat Minka.jpg", Picture.realName("in/ada/my+cat+Minka.jpg"));
    }

    @Test
    void theOwnerIsInTheNameAndTheCatInThePicture() {
        assertEquals(new Picture("in/ben/Tiger.jpg", "ben", "Tiger"), Picture.lookAt("in/ben/Tiger.jpg", "CAT Tiger, in a box"));
    }

    @Test
    void aShoppingListIsNotACat() {
        assertThrows(IllegalArgumentException.class, () -> Picture.lookAt("in/emil/shopping.txt", "two loaves of bread"));
    }
}
