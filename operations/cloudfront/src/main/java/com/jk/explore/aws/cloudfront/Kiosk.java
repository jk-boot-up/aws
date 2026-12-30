package com.jk.explore.aws.cloudfront;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * This class plays one of the many places of CloudFront. It keeps every page for a while, and checks the tickets of
 * subscribers. The tickets are real: they are made by Amazon's own library.
 */
final class Kiosk {

    private final PrintingHouse house;
    private final Duration keeps;
    private final Supplier<Instant> clock;
    private final PublicKey stamp;
    private final Map<String, Page> shelf = new HashMap<>();

    Kiosk(PrintingHouse house, Duration keeps, Supplier<Instant> clock, PublicKey stamp) {
        this.house = house;
        this.keeps = keeps;
        this.clock = clock;
        this.stamp = stamp;
    }

    String ask(String request) {
        String name = URI.create(request).getPath();
        if (name.startsWith("/subscribers/") && !hasTicket(request)) {
            return "sorry, not without a valid ticket";
        }
        Page page = shelf.get(name);
        if (page == null || !clock.get().isBefore(page.goodUntil())) {
            page = new Page(house.fetch(name), clock.get().plus(keeps));
            shelf.put(name, page);
        }
        return page.text();
    }

    void throwAway(String name) {
        shelf.remove(name);
    }

    /** The ticket says how long it is valid. The stamp proves that nobody has changed that, or the name of the page. */
    private boolean hasTicket(String request) {
        String query = URI.create(request).getRawQuery();
        if (query == null) {
            return false;
        }
        Map<String, String> ticket = Arrays.stream(query.split("&")).map(part -> part.split("=", 2)).collect(Collectors.toMap(p -> p[0], p -> p[1]));
        String rule = "{\"Statement\":[{\"Resource\":\"https://www.paper.example%s\",\"Condition\":{\"DateLessThan\":{\"AWS:EpochTime\":%s}}}]}"
                .formatted(URI.create(request).getPath(), ticket.get("Expires"));
        try {
            Signature check = Signature.getInstance("SHA1withRSA");     // The method that CloudFront uses for these tickets.
            check.initVerify(stamp);
            check.update(rule.getBytes(StandardCharsets.UTF_8));
            boolean real = check.verify(Base64.getDecoder().decode(ticket.get("Signature").replace('-', '+').replace('_', '=').replace('~', '/')));
            return real && clock.get().getEpochSecond() < Long.parseLong(ticket.get("Expires"));
        } catch (GeneralSecurityException | IllegalArgumentException unreadable) {
            return false;
        }
    }

    private record Page(String text, Instant goodUntil) {
    }
}
