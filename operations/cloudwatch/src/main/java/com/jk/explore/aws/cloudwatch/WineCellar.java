package com.jk.explore.aws.cloudwatch;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.IntStream;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.ComparisonOperator;
import software.amazon.awssdk.services.cloudwatch.model.Datapoint;
import software.amazon.awssdk.services.cloudwatch.model.Dimension;
import software.amazon.awssdk.services.cloudwatch.model.MetricDatum;
import software.amazon.awssdk.services.cloudwatch.model.StateValue;
import software.amazon.awssdk.services.cloudwatch.model.Statistic;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.InputLogEvent;

/** An old wine cellar. Thermometers report every minute, the staff write a diary, and a bell wakes the owner. But not for nothing. */
public final class WineCellar {

    private static final Region HERE = Region.EU_WEST_1;
    private static final String CELLAR = "WineCellar";
    private static final String BELL = "red-wine-too-warm";
    private static final String DIARY = "/cellar/diary";

    private final Story story = new Story();
    private final CloudWatchClient numbers;
    private final CloudWatchLogsClient diaries;
    private final Instant start = Instant.now().truncatedTo(ChronoUnit.HOURS).minus(2, ChronoUnit.HOURS);

    private WineCellar(CloudWatchClient numbers, CloudWatchLogsClient diaries) {
        this.numbers = numbers;
        this.diaries = diaries;
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        try (LocalCloud cloud = new LocalCloud();
                CloudWatchClient numbers = cloud.client(CloudWatchClient.builder(), HERE);
                CloudWatchLogsClient diaries = cloud.client(CloudWatchLogsClient.builder(), HERE)) {
            return new WineCellar(numbers, diaries).tell();
        }
    }

    private String tell() {
        story.moment("A NUMBER EVERY MINUTE");
        report("red", 0, 12, 12, 13, 12, 25, 12, 12, 13, 12, 12);
        report("white", 0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8);
        Datapoint red = summary("red");
        Datapoint white = summary("white");
        story.say("red wine,   ten minutes: " + red.sampleCount().intValue() + " numbers, average " + red.average() + ", highest " + red.maximum());
        story.say("white wine, ten minutes: " + white.sampleCount().intValue() + " numbers, average " + white.average() + ", highest " + white.maximum());
        story.say("the average looks fine, only the highest one shows that a door was open");

        story.moment("WHEN SHOULD THE BELL RING?");
        numbers.putMetricAlarm(a -> a.alarmName(BELL).namespace(CELLAR).metricName("Temperature").dimensions(room("red"))
                .statistic(Statistic.MAXIMUM).period(60).threshold(15.0).comparisonOperator(ComparisonOperator.GREATER_THAN_THRESHOLD)
                .evaluationPeriods(3).datapointsToAlarm(2).treatMissingData("breaching"));
        Watchman watchman = new Watchman(numbers.describeAlarms(a -> a.alarmNames(BELL)).metricAlarms().getFirst());
        story.say("the rule: too warm in 2 of the last 3 minutes");
        story.say("the open door, one minute at 25 degrees: " + watchman.look(minutes("red", 3, 3)));

        story.moment("A WARM NIGHT");
        report("red", 10, 14, 16, 17);
        StateValue state = watchman.look(minutes("red", 10, 3));
        story.say("14, then 16, then 17 degrees: " + state);
        numbers.setAlarmState(a -> a.alarmName(BELL).stateValue(state).stateReason("too warm in 2 of 3 minutes"));
        story.say("the owner looks at the list of bells that ring: " + numbers.describeAlarms(a -> a.stateValue(StateValue.ALARM))
                .metricAlarms().stream().map(bell -> bell.alarmName()).toList());

        story.moment("THE THERMOMETER SAYS NOTHING");
        report("red", 20, 12);
        story.say("one number, then silence for two minutes: " + watchman.look(minutes("red", 20, 3)));
        story.say("silence is not good news, somebody should go and look");

        story.moment("THE DIARY OF THE NIGHT");
        diaries.createLogGroup(g -> g.logGroupName(DIARY));
        diaries.createLogStream(s -> s.logGroupName(DIARY).logStreamName("staff"));
        List<String> lines = List.of("Tom counted the bottles", "ERROR the cooling machine makes a strange noise", "Tom fed the cat",
                "ERROR the cooling machine has stopped", "Tom called the owner");
        diaries.putLogEvents(e -> e.logGroupName(DIARY).logStreamName("staff").logEvents(IntStream.range(0, lines.size())
                .mapToObj(n -> InputLogEvent.builder().timestamp(start.plusSeconds(600 + n).toEpochMilli()).message(lines.get(n)).build()).toList()));
        story.say("the numbers say that it is warm, the diary says why:");
        diaries.filterLogEvents(f -> f.logGroupName(DIARY).filterPattern("ERROR")).events().forEach(event -> story.say("- " + event.message()));

        story.moment("HOW LONG IS IT KEPT");
        story.say("pages are thrown away after: " + kept());
        diaries.putRetentionPolicy(r -> r.logGroupName(DIARY).retentionInDays(30));
        story.say("and now after:               " + kept());
        return story.text();
    }

    private void report(String room, int minute, double... degrees) {
        numbers.putMetricData(d -> d.namespace(CELLAR).metricData(IntStream.range(0, degrees.length).mapToObj(n -> MetricDatum.builder()
                .metricName("Temperature").dimensions(room(room)).timestamp(start.plus(Duration.ofMinutes(minute + n))).value(degrees[n]).build()).toList()));
    }

    private static Dimension room(String room) {
        return Dimension.builder().name("Room").value(room).build();
    }

    private Datapoint summary(String room) {
        return numbers.getMetricStatistics(s -> s.namespace(CELLAR).metricName("Temperature").dimensions(room(room)).period(600)
                .startTime(start).endTime(start.plus(Duration.ofMinutes(10))).statistics(Statistic.AVERAGE, Statistic.MAXIMUM, Statistic.SAMPLE_COUNT))
                .datapoints().getFirst();
    }

    /** The highest value of each minute, or null when there is none. */
    private List<Double> minutes(String room, int from, int count) {
        return IntStream.range(from, from + count).mapToObj(minute -> {
            List<Datapoint> points = numbers.getMetricStatistics(s -> s.namespace(CELLAR).metricName("Temperature").dimensions(room(room)).period(60)
                    .startTime(start.plus(Duration.ofMinutes(minute))).endTime(start.plus(Duration.ofMinutes(minute + 1))).statistics(Statistic.MAXIMUM))
                    .datapoints();
            return points.isEmpty() ? null : points.getFirst().maximum();
        }).toList();
    }

    private String kept() {
        Integer days = diaries.describeLogGroups(g -> g.logGroupNamePrefix(DIARY)).logGroups().getFirst().retentionInDays();
        return days == null ? "never, and every page costs money" : days + " days";
    }
}
