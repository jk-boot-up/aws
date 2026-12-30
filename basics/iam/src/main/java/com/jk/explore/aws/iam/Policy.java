package com.jk.explore.aws.iam;

/** Writes the notes that say who may do what. Amazon calls such a note a policy. */
final class Policy {

    private Policy() {
    }

    static String allow(String action, String resource) {
        return note("Allow", action, resource);
    }

    static String deny(String action, String resource) {
        return note("Deny", action, resource);
    }

    /** The other half of a role: who may put on this coat. */
    static String mayWear(String who) {
        return """
                {"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Action": "sts:AssumeRole", "Principal": {"AWS": "%s"}}]}"""
                .formatted(who);
    }

    private static String note(String effect, String action, String resource) {
        return """
                {"Version": "2012-10-17", "Statement": [{"Effect": "%s", "Action": "%s", "Resource": "%s"}]}"""
                .formatted(effect, action, resource);
    }
}
