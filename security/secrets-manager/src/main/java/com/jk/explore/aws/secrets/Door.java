package com.jk.explore.aws.secrets;

/** The door knows two passwords: the newest one, and the one before. So nobody has to change at the very same second. */
final class Door {

    private String newest;
    private String before;

    Door(String password) {
        newest = password;
    }

    void learn(String password) {
        before = newest;
        newest = password;
    }

    boolean opens(String password) {
        return password.equals(newest) || password.equals(before);
    }
}
