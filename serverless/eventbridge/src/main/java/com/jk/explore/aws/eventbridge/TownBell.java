package com.jk.explore.aws.eventbridge;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequestEntry;
import software.amazon.awssdk.services.eventbridge.model.PutEventsResponse;
import software.amazon.awssdk.services.eventbridge.model.Target;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** A small town with one bell. Whoever rings it does not know who is listening. */
public final class TownBell {

    private static final Region HERE = Region.EU_WEST_1;
    private static final String TOWN = "town";

    private final Story story = new Story();
    private final EventBridgeClient bell;
    private final SqsClient letterboxes;

    private TownBell(EventBridgeClient bell, SqsClient letterboxes) {
        this.bell = bell;
        this.letterboxes = letterboxes;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud();
                EventBridgeClient bell = cloud.client(EventBridgeClient.builder(), HERE);
                SqsClient letterboxes = cloud.client(SqsClient.builder(), HERE)) {
            return new TownBell(bell, letterboxes).tell();
        }
    }

    private String tell() throws Exception {
        String bus = bell.createEventBus(b -> b.name(TOWN)).eventBusArn();

        story.moment("ONE BELL FOR THE WHOLE TOWN");
        PutEventsResponse nobody = ring(News.wedding("Rose and Tom"));
        story.say("a wedding is rung out, the bell worked: " + (nobody.failedEntryCount() == 0));
        story.say("nobody is listening yet, and nobody complains");

        story.moment("WHO WANTS TO HEAR WHAT");
        String newspaper = listener("newspaper", "{\"source\": [\"town.hall\"]}");
        String brigade = listener("brigade", "{\"detail-type\": [\"fire\"]}");
        ring(News.wedding("Ida and Max"));
        ring(News.fire("Mill Lane 4", 1));
        story.say("a wedding and a fire, the newspaper hears: " + letters(newspaper).size() + ", the fire brigade: " + letters(brigade).size());

        story.moment("ONLY FROM THE THIRD FLOOR UP");
        String ladder = letterbox("ladder");
        bell.putRule(r -> r.name("ladder").eventBusName(TOWN)
                .eventPattern("{\"detail-type\": [\"fire\"], \"detail\": {\"floor\": [{\"numeric\": [\">=\", 3]}]}}"));
        bell.putTargets(t -> t.rule("ladder").eventBusName(TOWN).targets(Target.builder().id("ladder").arn(ladder)
                .inputTransformer(i -> i.inputPathsMap(Map.of("address", "$.detail.address", "floor", "$.detail.floor"))
                        .inputTemplate("\"<address>, floor <floor>\"")).build()));
        ring(News.fire("Mill Lane 4", 1));
        ring(News.fire("Tower Street 9", 5));
        List<Message> calls = letters(ladder);
        story.say("two fires, on the first and on the fifth floor, the long ladder is called: " + calls.size() + " time");

        story.moment("JUST THE ADDRESS, PLEASE");
        story.say("the driver does not read a long report, only: " + calls.getFirst().body());

        story.moment("SOMEBODY NEW IN TOWN");
        String archive = bell.createArchive(a -> a.archiveName("chronicle").eventSourceArn(bus)).archiveArn();
        ring(News.wedding("Eva and Paul"));
        String florist = listener("florist", "{\"detail-type\": [\"wedding\"]}");
        ring(News.wedding("Lea and Jan"));
        story.say("a florist opens and wants to hear of weddings, the bell ringer changes nothing");
        story.say("heard since then: " + letters(florist).size() + ", the wedding before that was missed");

        story.moment("THE TOWN CHRONICLE");
        letters(newspaper);
        bell.startReplay(r -> r.replayName("again").eventSourceArn(archive).destination(d -> d.arn(bus))
                .eventStartTime(Instant.now().minus(1, ChronoUnit.HOURS)).eventEndTime(Instant.now().plus(1, ChronoUnit.MINUTES)));
        story.say("the chronicle is read out again, the florist hears: " + letters(florist).size());
        story.say("but the newspaper hears it all again too: " + letters(newspaper).size());
        return story.text();
    }

    private PutEventsResponse ring(News news) {
        return bell.putEvents(e -> e.entries(PutEventsRequestEntry.builder().eventBusName(TOWN).source("town.hall")
                .detailType(news.kind()).detail(news.detail()).build()));
    }

    /** A letterbox, and the rule that says what is put into it. */
    private String listener(String who, String pattern) {
        String box = letterbox(who);
        bell.putRule(r -> r.name(who).eventBusName(TOWN).eventPattern(pattern));
        bell.putTargets(t -> t.rule(who).eventBusName(TOWN).targets(Target.builder().id(who).arn(box).build()));
        return box;
    }

    private String letterbox(String who) {
        String url = letterboxes.createQueue(q -> q.queueName(who)).queueUrl();
        return letterboxes.getQueueAttributes(a -> a.queueUrl(url).attributeNames(QueueAttributeName.QUEUE_ARN))
                .attributes().get(QueueAttributeName.QUEUE_ARN);
    }

    /** Empties a letterbox. */
    private List<Message> letters(String box) throws InterruptedException {
        Thread.sleep(500);
        String url = letterboxes.getQueueUrl(q -> q.queueName(box.substring(box.lastIndexOf(':') + 1))).queueUrl();
        List<Message> letters = letterboxes.receiveMessage(r -> r.queueUrl(url).maxNumberOfMessages(10)).messages();
        letters.forEach(letter -> letterboxes.deleteMessage(d -> d.queueUrl(url).receiptHandle(letter.receiptHandle())));
        return letters;
    }
}
