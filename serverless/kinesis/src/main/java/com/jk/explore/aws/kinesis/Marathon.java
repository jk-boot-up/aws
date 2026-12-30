package com.jk.explore.aws.kinesis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kinesis.KinesisClient;
import software.amazon.awssdk.services.kinesis.model.GetRecordsResponse;
import software.amazon.awssdk.services.kinesis.model.Record;
import software.amazon.awssdk.services.kinesis.model.Shard;
import software.amazon.awssdk.services.kinesis.model.ShardIteratorType;

/** A marathon. Every runner has a chip in the shoe, and mats on the road report who has just passed. */
public final class Marathon {

    private static final List<String> RUNNERS = List.of("Ana", "Ben", "Cleo", "Dan", "Eva", "Finn");
    private static final List<Integer> MATS = List.of(10, 20, 30);

    private final Story story = new Story();
    private final KinesisClient belts;

    private Marathon(KinesisClient belts) {
        this.belts = belts;
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        System.setProperty("aws.cborEnabled", "false");     // The stand-in reads JSON, and not the shorter binary form.
        try (LocalCloud cloud = new LocalCloud(); KinesisClient belts = cloud.client(KinesisClient.builder(), Region.EU_WEST_1)) {
            return new Marathon(belts).tell();
        }
    }

    private String tell() {
        open("race", 2);

        story.moment("EVERY TIME GOES ONTO A BELT");
        Map<String, List<String>> beltOf = new TreeMap<>();
        MATS.forEach(km -> RUNNERS.forEach(runner ->
                beltOf.computeIfAbsent(report("race", runner, km), belt -> new ArrayList<>()).add(runner)));
        beltOf.forEach((belt, runners) -> story.say("belt " + belt + ": " + runners.stream().distinct().collect(Collectors.joining(", "))));
        story.say("every runner always stays on the same belt");

        story.moment("IN THE RIGHT ORDER");
        List<String> all = readAll("race");
        story.say("Ana, as she is read: " + of("Ana", all));
        story.say("the first four on belt 0: " + read("race", 0, null).stream().limit(4).map(Marathon::text).toList());
        story.say("the first two on belt 1:  " + read("race", 1, null).stream().limit(2).map(Marathon::text).toList());
        story.say("who was first over a mat on different belts, no belt can say");

        story.moment("TWO READERS, ONE RACE");
        story.say("the commentator has read: " + readAll("race").size());
        story.say("the results team has read: " + readAll("race").size() + ", nothing was taken away");

        story.moment("A COFFEE BREAK");
        List<Record> morning = read("race", 0, null).subList(0, 5);
        String bookmark = morning.getLast().sequenceNumber();
        story.say("the commentator reads five and puts in a bookmark");
        List<Record> afterwards = read("race", 0, bookmark);
        story.say("after the coffee it goes on with: " + text(afterwards.getFirst()) + ", still to read: " + afterwards.size());
        Results results = new Results();
        morning.forEach(time -> results.write(text(time)));
        read("race", 0, null).forEach(time -> results.write(text(time)));
        story.say("without the bookmark, everything again: " + results.received() + " read, " + results.different() + " different");

        story.moment("A STAR IN THE RACE");
        open("star", 8);
        List<String> crowd = IntStream.range(0, 80).mapToObj(n -> report("star", "runner " + n, 10)).distinct().toList();
        List<String> star = IntStream.range(0, 80).mapToObj(n -> report("star", "Zola", n)).distinct().toList();
        story.say("eighty runners, one report each: " + crowd.size() + " belts are busy");
        story.say("one star, eighty reports:        " + star.size() + " belt is busy, and seven are of no help");

        story.moment("THE RACE ONCE MORE");
        story.say("in the evening the photo team arrives, and reads from the start: " + readAll("race").size());
        story.say("how long the belts keep everything: " + belts.describeStreamSummary(s -> s.streamName("race"))
                .streamDescriptionSummary().retentionPeriodHours() + " hours");
        return story.text();
    }

    private void open(String race, int belts) {
        this.belts.createStream(s -> s.streamName(race).shardCount(belts));
        this.belts.waiter().waitUntilStreamExists(s -> s.streamName(race));
    }

    /** Puts a time onto the belt that belongs to this runner, and says which one it was. */
    private String report(String race, String runner, int km) {
        String shard = belts.putRecord(r -> r.streamName(race).partitionKey(runner)
                .data(SdkBytes.fromUtf8String(runner + " " + km + " km"))).shardId();
        return shard.substring(shard.length() - 1);
    }

    private List<String> readAll(String race) {
        List<String> all = new ArrayList<>();
        for (int belt = 0; belt < belts.listShards(s -> s.streamName(race)).shards().size(); belt++) {
            read(race, belt, null).forEach(time -> all.add(text(time)));
        }
        return all;
    }

    /** Reads one belt, from the beginning or from behind a bookmark. Reading does not remove anything. */
    private List<Record> read(String race, int belt, String bookmark) {
        Shard shard = belts.listShards(s -> s.streamName(race)).shards().get(belt);
        String place = belts.getShardIterator(i -> i.streamName(race).shardId(shard.shardId())
                .shardIteratorType(bookmark == null ? ShardIteratorType.TRIM_HORIZON : ShardIteratorType.AFTER_SEQUENCE_NUMBER)
                .startingSequenceNumber(bookmark)).shardIterator();
        GetRecordsResponse page = belts.getRecords(r -> r.shardIterator(place));
        return page.records();
    }

    private static List<String> of(String runner, List<String> times) {
        return times.stream().filter(time -> time.startsWith(runner)).map(time -> time.substring(runner.length() + 1)).toList();
    }

    private static String text(Record time) {
        return time.data().asUtf8String();
    }
}
