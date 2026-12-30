package com.jk.explore.aws.iam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PolicyTest {

    @Test
    void aNoteSaysWhatIsAllowedAndWhere() {
        assertEquals("{\"Version\": \"2012-10-17\", \"Statement\": [{\"Effect\": \"Allow\", \"Action\": \"s3:GetObject\","
                + " \"Resource\": \"arn:aws:s3:::office/feeding/*\"}]}", Policy.allow("s3:GetObject", "arn:aws:s3:::office/feeding/*"));
    }

    @Test
    void aNoteCanAlsoForbid() {
        assertTrue(Policy.deny("s3:*", "arn:aws:s3:::office/safe/*").contains("\"Effect\": \"Deny\""));
    }

    @Test
    void aCoatNamesTheOneWhoMayWearIt() {
        String note = Policy.mayWear("arn:aws:iam::123456789012:user/mia");
        assertTrue(note.contains("\"Principal\": {\"AWS\": \"arn:aws:iam::123456789012:user/mia\"}"));
        assertTrue(note.contains("sts:AssumeRole"));
    }
}
