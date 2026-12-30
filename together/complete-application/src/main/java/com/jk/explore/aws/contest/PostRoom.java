package com.jk.explore.aws.contest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/**
 * This class plays the part of Lambda that empties a letterbox: it wakes the function for every letter, and throws the letter
 * away when all went well. If not, the letter stays, and comes again. After three tries, SQS itself puts it aside.
 */
final class PostRoom {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final SqsClient letterboxes;
    private final LambdaRuntime function;
    private final Map<String, Integer> tries = new HashMap<>();
    private String lastGood;
    private int triesOfTheLastFailure;

    PostRoom(SqsClient letterboxes, LambdaRuntime function) throws IOException, InterruptedException {
        this.letterboxes = letterboxes;
        this.function = function;
        work();     // S3 has sent a greeting, to see whether the letterbox works.
    }

    /** Until nothing is left in the letterbox. */
    void work() throws IOException, InterruptedException {
        for (int round = 0; round < 100 && inside("cat-contest-arrivals") > 0; round++) {
            List<Message> letters = letterboxes.receiveMessage(r -> r.queueUrl(box("cat-contest-arrivals"))).messages();
            if (letters.isEmpty()) {
                Thread.sleep(100);
            }
            for (Message letter : letters) {
                tries.merge(letter.messageId(), 1, Integer::sum);
                if (function.wake(letter.body())) {
                    letterboxes.deleteMessage(d -> d.queueUrl(box("cat-contest-arrivals")).receiptHandle(letter.receiptHandle()));
                    lastGood = letter.body();
                } else {
                    triesOfTheLastFailure = tries.get(letter.messageId());
                }
            }
        }
    }

    /** Queues promise that a letter arrives at least once. Sometimes that means twice. */
    void deliverAgain() {
        letterboxes.sendMessage(s -> s.queueUrl(box("cat-contest-arrivals")).messageBody(lastGood));
    }

    int waiting() {
        return inside("cat-contest-arrivals");
    }

    int difficultCases() {
        return inside("cat-contest-difficult");
    }

    int triesOfTheLastFailure() {
        return triesOfTheLastFailure;
    }

    /** What the jury has heard since the last time. */
    List<String> news() throws IOException {
        List<String> cats = new ArrayList<>();
        for (Message letter : letterboxes.receiveMessage(r -> r.queueUrl(box("cat-contest-jury")).maxNumberOfMessages(10)).messages()) {
            JsonNode event = JSON.readTree(letter.body());
            cats.add(event.get("detail-type").asText() + ": " + event.at("/detail/cat").asText());
            letterboxes.deleteMessage(d -> d.queueUrl(box("cat-contest-jury")).receiptHandle(letter.receiptHandle()));
        }
        return cats;
    }

    private int inside(String name) {
        return letterboxes.getQueueAttributes(a -> a.queueUrl(box(name)).attributeNames(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES,
                QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)).attributes().values().stream().mapToInt(Integer::parseInt).sum();
    }

    private String box(String name) {
        return letterboxes.getQueueUrl(q -> q.queueName(name)).queueUrl();
    }
}
