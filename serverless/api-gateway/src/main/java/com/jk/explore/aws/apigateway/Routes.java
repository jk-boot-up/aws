package com.jk.explore.aws.apigateway;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Finds the route for a request. A route with fixed words is better than one with a gap, such as {name}. */
final class Routes {

    private final List<String> routeKeys;

    Routes(Collection<String> routeKeys) {
        this.routeKeys = new ArrayList<>(routeKeys);
        this.routeKeys.sort((a, b) -> Long.compare(gaps(a), gaps(b)));
    }

    Optional<Visit> find(String method, String path) {
        return routeKeys.stream().map(key -> match(key, method + " " + path)).flatMap(Optional::stream).findFirst();
    }

    private static Optional<Visit> match(String routeKey, String request) {
        String[] wanted = routeKey.split("[ /]+");
        String[] given = request.split("[ /]+");
        if (wanted.length != given.length) {
            return Optional.empty();
        }
        Map<String, String> filled = new HashMap<>();
        for (int i = 0; i < wanted.length; i++) {
            if (wanted[i].startsWith("{")) {
                filled.put(wanted[i].substring(1, wanted[i].length() - 1), given[i]);
            } else if (!wanted[i].equals(given[i])) {
                return Optional.empty();
            }
        }
        return Optional.of(new Visit(routeKey, request.substring(request.indexOf(' ') + 1), Map.copyOf(filled)));
    }

    private static long gaps(String routeKey) {
        return routeKey.chars().filter(c -> c == '{').count();
    }
}
