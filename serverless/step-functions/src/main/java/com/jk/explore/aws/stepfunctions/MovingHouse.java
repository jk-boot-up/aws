package com.jk.explore.aws.stepfunctions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.sfn.SfnClient;
import software.amazon.awssdk.services.sfn.model.DescribeExecutionResponse;
import software.amazon.awssdk.services.sfn.model.ExecutionStatus;
import software.amazon.awssdk.services.sfn.model.HistoryEvent;
import software.amazon.awssdk.services.sfn.model.HistoryEventType;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;

/** A family moves house. The plan hangs on the door, and somebody ticks off every step. */
public final class MovingHouse {

    private static final Region HERE = Region.EU_WEST_1;
    private static final ObjectMapper JSON = new ObjectMapper();

    private MovingHouse() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (LocalCloud cloud = new LocalCloud();
                SfnClient plans = cloud.client(SfnClient.builder(), HERE);
                DynamoDbClient lists = cloud.client(DynamoDbClient.builder(), HERE);
                SqsClient letterboxes = cloud.client(SqsClient.builder(), HERE)) {
            cloud.runWorkflows();
            table(lists, "boxes");
            String doorbell = letterboxes.createQueue(q -> q.queueName("doorbell")).queueUrl();
            String text = plan(doorbell);
            String plan = plans.createStateMachine(m -> m.name("moving-house").roleArn("arn:aws:iam::123456789012:role/movers")
                    .definition(text)).stateMachineArn();

            story.moment("A PLAN ON THE DOOR");
            String small = start(plans, plan, "small-flat", "{\"rooms\": [\"kitchen\"], \"piano\": false}");
            sign(plans, letterboxes, doorbell);
            story.say("a small flat, no piano, the plan ends: " + end(plans, small).statusAsString());
            story.say("steps that were ticked off: " + steps(plans, small));

            story.moment("ALL ROOMS AT THE SAME TIME");
            String house = start(plans, plan, "big-house", "{\"rooms\": [\"kitchen\", \"attic\", \"cellar\"], \"piano\": true}");
            Message question = ring(letterboxes, doorbell);
            story.say("a big house with three rooms, boxes on the list: " + lists.scan(s -> s.tableName("boxes")).count());

            story.moment("A PIANO, OR NOT");
            story.say("the small flat passed 'Order a crane': " + steps(plans, small).contains("Order a crane"));
            story.say("the big house passed 'Order a crane':  " + steps(plans, house).contains("Order a crane"));

            story.moment("THE LIFT IS BROKEN");
            story.say("tries with the lift: " + count(plans, house, HistoryEventType.TASK_FAILED));
            story.say("then plan B: " + steps(plans, house).contains("Take the stairs"));

            story.moment("WAITING FOR A SIGNATURE");
            story.say("the new neighbour has to sign, the plan waits: " + (status(plans, house) == ExecutionStatus.RUNNING));
            sign(plans, letterboxes, doorbell, question);
            DescribeExecutionResponse done = end(plans, house);
            story.say("the neighbour signs, the plan ends: " + done.statusAsString());
            story.say("signed by: " + JSON.readTree(done.output()).at("/signature/by").asText());

            story.moment("THE DIARY OF THE MOVE");
            steps(plans, house).stream().distinct().forEach(step -> story.say("- " + step));
        }
        return story.text();
    }

    static String plan(String doorbell) throws IOException {
        try (InputStream file = MovingHouse.class.getResourceAsStream("/moving-house.asl.json")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8).replace("${DOORBELL}", doorbell);
        }
    }

    private static void table(DynamoDbClient lists, String name) {
        lists.createTable(t -> t.tableName(name).billingMode(BillingMode.PAY_PER_REQUEST)
                .attributeDefinitions(AttributeDefinition.builder().attributeName("room").attributeType(ScalarAttributeType.S).build())
                .keySchema(KeySchemaElement.builder().attributeName("room").keyType(KeyType.HASH).build()));
    }

    private static String start(SfnClient plans, String plan, String name, String input) {
        return plans.startExecution(s -> s.stateMachineArn(plan).name(name).input(input)).executionArn();
    }

    /** The plan has put a question into the letterbox, with a slip of paper that belongs to exactly this move. */
    private static Message ring(SqsClient letterboxes, String doorbell) throws InterruptedException {
        for (int i = 0; i < 300; i++) {
            List<Message> letters = letterboxes.receiveMessage(r -> r.queueUrl(doorbell)).messages();
            if (!letters.isEmpty()) {
                return letters.getFirst();
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("nobody rang");
    }

    private static void sign(SfnClient plans, SqsClient letterboxes, String doorbell) throws Exception {
        sign(plans, letterboxes, doorbell, ring(letterboxes, doorbell));
    }

    private static void sign(SfnClient plans, SqsClient letterboxes, String doorbell, Message question) throws Exception {
        JsonNode slip = JSON.readTree(question.body());
        plans.sendTaskSuccess(t -> t.taskToken(slip.get("slip").asText()).output("{\"by\": \"Mrs Green\"}"));
        letterboxes.deleteMessage(d -> d.queueUrl(doorbell).receiptHandle(question.receiptHandle()));
    }

    private static ExecutionStatus status(SfnClient plans, String move) {
        return plans.describeExecution(d -> d.executionArn(move)).status();
    }

    private static DescribeExecutionResponse end(SfnClient plans, String move) throws InterruptedException {
        for (int i = 0; i < 300 && status(plans, move) == ExecutionStatus.RUNNING; i++) {
            Thread.sleep(100);
        }
        return plans.describeExecution(d -> d.executionArn(move));
    }

    private static List<String> steps(SfnClient plans, String move) {
        return history(plans, move).stream().filter(e -> e.stateEnteredEventDetails() != null)
                .map(e -> e.stateEnteredEventDetails().name()).toList();
    }

    private static long count(SfnClient plans, String move, HistoryEventType type) {
        return history(plans, move).stream().filter(e -> e.type() == type).count();
    }

    private static List<HistoryEvent> history(SfnClient plans, String move) {
        return plans.getExecutionHistory(h -> h.executionArn(move).maxResults(1000)).events();
    }
}
