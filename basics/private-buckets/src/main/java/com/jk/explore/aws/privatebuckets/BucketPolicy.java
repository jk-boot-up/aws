package com.jk.explore.aws.privatebuckets;

/** The note that hangs on the vault itself, and says who may come. */
final class BucketPolicy {

    private BucketPolicy() {
    }

    static String everybodyMayRead(String bucket, String which) {
        return """
                {"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Principal": "*", "Action": "s3:GetObject", "Resource": "arn:aws:s3:::%s/%s"}]}"""
                .formatted(bucket, which);
    }

    /** A very simple check: does this note let everybody read everything? */
    static boolean opensEverything(String note, String bucket) {
        return note.contains("\"Principal\": \"*\"") && note.contains("arn:aws:s3:::" + bucket + "/*\"");
    }
}
