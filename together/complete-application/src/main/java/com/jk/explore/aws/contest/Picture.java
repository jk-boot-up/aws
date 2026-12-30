package com.jk.explore.aws.contest;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** What the reception finds out about a picture. */
record Picture(String key, String owner, String cat) {

    /** In the letter, a space in the name of a file is written as a plus sign. That is easily forgotten. */
    static String realName(String nameInTheLetter) {
        return URLDecoder.decode(nameInTheLetter, StandardCharsets.UTF_8);
    }

    static Picture lookAt(String key, String contents) {
        if (!contents.startsWith("CAT ")) {
            throw new IllegalArgumentException("that is not a cat: " + key);
        }
        return new Picture(key, key.split("/")[1], contents.substring(4, contents.indexOf(',')));
    }
}
