package com.jk.explore.aws.costs;

import java.math.BigDecimal;
import java.util.List;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.budgets.BudgetsClient;
import software.amazon.awssdk.services.budgets.model.BudgetType;
import software.amazon.awssdk.services.budgets.model.ComparisonOperator;
import software.amazon.awssdk.services.budgets.model.Notification;
import software.amazon.awssdk.services.budgets.model.NotificationType;
import software.amazon.awssdk.services.budgets.model.NotificationWithSubscribers;
import software.amazon.awssdk.services.budgets.model.Subscriber;
import software.amazon.awssdk.services.budgets.model.SubscriptionType;
import software.amazon.awssdk.services.budgets.model.ThresholdType;
import software.amazon.awssdk.services.budgets.model.TimeUnit;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.Address;
import software.amazon.awssdk.services.ec2.model.DomainType;
import software.amazon.awssdk.services.ec2.model.ResourceType;
import software.amazon.awssdk.services.ec2.model.Tag;
import software.amazon.awssdk.services.ec2.model.Volume;

/** A holiday house that belongs to a whole family. Everybody switches something on, and nobody knows what is still running. */
public final class HolidayHouse {

    private static final String FAMILY = "123456789012";

    private final Story story = new Story();
    private final Ec2Client house;
    private final BudgetsClient cashBox;

    private HolidayHouse(Ec2Client house, BudgetsClient cashBox) {
        this.house = house;
        this.cashBox = cashBox;
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        try (LocalCloud cloud = new LocalCloud();
                Ec2Client house = cloud.client(Ec2Client.builder(), Region.EU_WEST_1);
                BudgetsClient cashBox = cloud.client(BudgetsClient.builder(), Region.AWS_GLOBAL)) {
            return new HolidayHouse(house, cashBox).tell();
        }
    }

    private String tell() {
        summerIsOver();

        story.moment("THE FAMILY HAS LEFT");
        story.say("nobody is in the house, still running: " + (looseDisks().size() + looseAddresses().size()) + " things");
        story.say("disks that belong to no computer: " + looseDisks().stream().map(Volume::size).sorted().map(size -> size + " GB").toList());
        story.say("addresses that lead nowhere: " + looseAddresses().size());

        story.moment("WHOSE IS THIS?");
        looseDisks().stream().sorted(java.util.Comparator.comparing(Volume::size)).forEach(disk ->
                story.say("the disk with " + disk.size() + " GB: " + disk.tags().stream().filter(tag -> tag.key().equals("owner"))
                        .map(tag -> "belongs to " + tag.value()).findFirst().orElse("no name on it, now everybody has to be asked")));

        story.moment("A SMALL LAMP, ALL MONTH LONG");
        story.say("a lamp that is never switched off:   " + Meter.hours(30, 24) + " hours a month");
        story.say("only on 22 working days, ten hours:  " + Meter.hours(22, 10) + " hours a month");
        story.say("so switching it off saves: " + Meter.savedPercent(Meter.hours(30, 24), Meter.hours(22, 10)) + " percent");

        story.moment("A LIMIT THAT CALLS YOU");
        Forecast tenth = new Forecast(limit(), 10, 30, 6.0);
        cashBox.createBudget(b -> b.accountId(FAMILY)
                .budget(budget -> budget.budgetName("holiday-house").budgetType(BudgetType.COST).timeUnit(TimeUnit.MONTHLY)
                        .budgetLimit(l -> l.amount(BigDecimal.valueOf(limit())).unit("USD")))
                .notificationsWithSubscribers(call(NotificationType.ACTUAL, 50), call(NotificationType.ACTUAL, 100), call(NotificationType.FORECASTED, 100)));
        story.say("the limit for a month is 10, on the tenth day 6 are gone");
        story.say("if it goes on like this, at the end of the month: " + tenth.endOfMonth());
        List<Notification> calls = cashBox.describeNotificationsForBudget(n -> n.accountId(FAMILY).budgetName("holiday-house")).notifications();
        calls.forEach(call -> story.say("- " + (call.notificationType() == NotificationType.ACTUAL ? "spent" : "expected") + " more than "
                + call.threshold().intValue() + " percent: " + (tenth.rings(call) ? "the telephone rings" : "silence")));

        story.moment("LIGHTS OFF");
        looseAddresses().forEach(address -> house.releaseAddress(r -> r.allocationId(address.allocationId())));
        looseDisks().forEach(disk -> {
            house.createSnapshot(s -> s.volumeId(disk.volumeId()).description("before the disk was thrown away"));
            house.deleteVolume(d -> d.volumeId(disk.volumeId()));
        });
        story.say("a photograph of every disk, then away with it, still running: " + (looseDisks().size() + looseAddresses().size()));
        story.say("the limit has only called, it has switched nothing off: that was us");
        return story.text();
    }

    private static int limit() {
        return 10;
    }

    /** What is left behind when the computers are gone. */
    private void summerIsOver() {
        house.createVolume(v -> v.availabilityZone("eu-west-1a").size(100).tagSpecifications(t -> t.resourceType(ResourceType.VOLUME)
                .tags(Tag.builder().key("owner").value("Aunt Olga").build())));
        house.createVolume(v -> v.availabilityZone("eu-west-1a").size(500));
        house.allocateAddress(a -> a.domain(DomainType.VPC));
    }

    private List<Volume> looseDisks() {
        return house.describeVolumes(v -> v.filters(f -> f.name("status").values("available"))).volumes();
    }

    private List<Address> looseAddresses() {
        return house.describeAddresses().addresses().stream().filter(address -> address.associationId() == null).toList();
    }

    private static NotificationWithSubscribers call(NotificationType type, double percent) {
        return NotificationWithSubscribers.builder()
                .notification(n -> n.notificationType(type).comparisonOperator(ComparisonOperator.GREATER_THAN).threshold(percent).thresholdType(ThresholdType.PERCENTAGE))
                .subscribers(Subscriber.builder().subscriptionType(SubscriptionType.EMAIL).address("family@example.com").build()).build();
    }
}
