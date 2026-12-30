package com.jk.explore.aws.cloudfront;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudfront.CloudFrontUtilities;
import software.amazon.awssdk.services.cloudfront.model.CannedSignerRequest;
import software.amazon.awssdk.services.route53.Route53Client;
import software.amazon.awssdk.services.route53.model.Change;
import software.amazon.awssdk.services.route53.model.ChangeAction;
import software.amazon.awssdk.services.route53.model.HealthCheckType;
import software.amazon.awssdk.services.route53.model.RRType;
import software.amazon.awssdk.services.route53.model.ResourceRecord;
import software.amazon.awssdk.services.route53.model.ResourceRecordSetFailover;

/** A newspaper is printed in one place and read all over the world. So there is a kiosk in every city. */
public final class NewsStand {

    private static final String PAPER = "https://www.paper.example";

    private NewsStand() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        AtomicReference<Instant> clock = new AtomicReference<>(Instant.parse("2030-05-01T06:00:00Z"));
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair stamp = generator.generateKeyPair();
        PrintingHouse house = new PrintingHouse();
        Kiosk tokyo = new Kiosk(house, Duration.ofHours(24), clock::get, stamp.getPublic());
        Kiosk lima = new Kiosk(house, Duration.ofHours(24), clock::get, stamp.getPublic());

        story.moment("A KIOSK IN EVERY CITY");
        house.print("/front-page", "sunny in May");
        for (int reader = 0; reader < 1_000; reader++) {
            tokyo.ask("/front-page");
            lima.ask("/front-page");
        }
        story.say("two cities, a thousand readers each, trips to the printing house: " + house.trips());

        story.moment("YESTERDAY'S PAPER");
        house.print("/front-page", "rain in May");
        story.say("a new front page is printed, in Tokyo they read: " + tokyo.ask("/front-page"));
        clock.updateAndGet(now -> now.plus(Duration.ofHours(24)));
        story.say("a day later: " + tokyo.ask("/front-page"));

        story.moment("A MISTAKE ON THE FRONT PAGE");
        house.print("/front-page", "snow in May");
        story.say("the printing house was wrong again, in Tokyo they read: " + tokyo.ask("/front-page"));
        List.of(tokyo, lima).forEach(kiosk -> kiosk.throwAway("/front-page"));
        story.say("everybody is asked to throw it away, now they read: " + tokyo.ask("/front-page"));
        house.print("/picture-2", "a better picture");
        story.say("easier: a new name for every new picture, /picture-2: " + tokyo.ask("/picture-2"));

        story.moment("ONLY FOR SUBSCRIBERS");
        house.print("/subscribers/crossword", "4 down: a bird that cannot fly");
        CannedSignerRequest wish = CannedSignerRequest.builder().resourceUrl(PAPER + "/subscribers/crossword").keyPairId("K-PAPER")
                .privateKey(stamp.getPrivate()).expirationDate(clock.get().plus(Duration.ofHours(1))).build();
        String ticket = CloudFrontUtilities.create().getSignedUrlWithCannedPolicy(wish).url().substring(PAPER.length());
        story.say("without a ticket: " + tokyo.ask("/subscribers/crossword"));
        story.say("with a ticket:    " + tokyo.ask(ticket));
        story.say("the ticket for another page: " + tokyo.ask(ticket.replace("crossword", "secrets")));
        clock.updateAndGet(now -> now.plus(Duration.ofHours(2)));
        story.say("two hours later:  " + tokyo.ask(ticket));

        story.moment("WHERE IS THE PAPER TODAY?");
        try (LocalCloud cloud = new LocalCloud(); Route53Client signs = cloud.client(Route53Client.builder(), Region.AWS_GLOBAL)) {
            SignPost post = signPost(signs);
            story.say("the sign says: go to " + post.whereIs("www.paper.example."));
            post.isIll("192.0.2.10");
            story.say("the house by the river is under water, the sign says: go to " + post.whereIs("www.paper.example."));
            story.say("but whoever has read the sign remembers it for: " + post.remembered("www.paper.example.") + " seconds");
        }
        return story.text();
    }

    /** One name, and two addresses: the second one only counts when the first one does not answer. The addresses are reserved for examples. */
    private static SignPost signPost(Route53Client signs) {
        String zone = signs.createHostedZone(z -> z.name("paper.example.").callerReference("paper")).hostedZone().id();
        String river = check(signs, "192.0.2.10");
        String hill = check(signs, "192.0.2.20");
        signs.changeResourceRecordSets(c -> c.hostedZoneId(zone).changeBatch(b -> b.changes(
                sign("river", ResourceRecordSetFailover.PRIMARY, "192.0.2.10", river), sign("hill", ResourceRecordSetFailover.SECONDARY, "192.0.2.20", hill))));
        return new SignPost(signs, zone);
    }

    private static String check(Route53Client signs, String address) {
        return signs.createHealthCheck(h -> h.callerReference(address).healthCheckConfig(c -> c.ipAddress(address).port(443)
                .type(HealthCheckType.HTTPS).resourcePath("/are-you-well"))).healthCheck().id();
    }

    private static Change sign(String name, ResourceRecordSetFailover rank, String address, String check) {
        return Change.builder().action(ChangeAction.CREATE).resourceRecordSet(r -> r.name("www.paper.example.").type(RRType.A).ttl(60L)
                .setIdentifier(name).failover(rank).healthCheckId(check).resourceRecords(ResourceRecord.builder().value(address).build())).build();
    }
}
