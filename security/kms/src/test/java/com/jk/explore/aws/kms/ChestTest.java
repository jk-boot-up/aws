package com.jk.explore.aws.kms;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.crypto.AEADBadTagException;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.SdkBytes;

class ChestTest {

    private static final byte[] BOOK = "lavender 2, amber 1".getBytes(StandardCharsets.UTF_8);
    private static final SdkBytes LOCKED = SdkBytes.fromUtf8String("the locked small key");
    private final byte[] key = new byte[32];

    @Test
    void theRightKeyOpensIt() throws Exception {
        assertArrayEquals(BOOK, Chest.lock(BOOK, key, LOCKED).open(key));
    }

    @Test
    void anotherKeyDoesNot() throws Exception {
        byte[] other = new byte[32];
        other[0] = 1;
        Chest chest = Chest.lock(BOOK, key, LOCKED);
        assertThrows(AEADBadTagException.class, () -> chest.open(other));
    }

    @Test
    void theSameBookNeverLooksTheSame() throws Exception {
        assertFalse(Arrays.equals(Chest.lock(BOOK, key, LOCKED).contents(), Chest.lock(BOOK, key, LOCKED).contents()));
    }
}
