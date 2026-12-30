package com.jk.explore.aws.rds;

/** What an error of the database means for the program that gets it. The first two letters of the code say what kind it is. */
record Trouble(String code) {

    String advice() {
        if (code == null) {
            return "an error";
        }
        return switch (code.substring(0, 2)) {
            case "08", "57" -> "no answer, please try again in a moment";
            case "25" -> "this book is only for reading";
            case "23" -> "that stands in the book already";
            default -> "an error, and trying again will not help";
        };
    }
}
