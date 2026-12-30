package com.jk.explore.aws.apigateway;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import software.amazon.awssdk.services.apigatewayv2.ApiGatewayV2Client;
import software.amazon.awssdk.services.apigatewayv2.model.AuthorizationType;
import software.amazon.awssdk.services.apigatewayv2.model.Route;
import software.amazon.awssdk.services.apigatewayv2.model.RouteSettings;

/**
 * This class plays the API Gateway. The stand-in for AWS only keeps the plan of a gate, but lets nobody through.
 * So this gate reads the plan, as it was written with Amazon's own library, and does what the documentation says.
 */
final class Gate implements AutoCloseable {

    private final HttpServer server;
    private final Map<String, Route> plan = new HashMap<>();
    private final Map<String, String> craftsmanOf = new HashMap<>();
    private final Map<String, Bucket> buckets = new HashMap<>();
    private final Map<String, Craftsman> craftsmen;
    private final Predicate<String> passIsGood;
    private final Routes routes;
    private Visit lastVisit;
    private String trouble = "nothing";
    private int passedOn;

    Gate(ApiGatewayV2Client plans, String api, Map<String, Craftsman> craftsmen, Predicate<String> passIsGood, LongSupplier clock)
            throws IOException {
        this.craftsmen = craftsmen;
        this.passIsGood = passIsGood;
        plans.getRoutes(r -> r.apiId(api)).items().forEach(route -> {
            plan.put(route.routeKey(), route);
            String uri = plans.getIntegration(i -> i.apiId(api).integrationId(route.target().replace("integrations/", ""))).integrationUri();
            craftsmanOf.put(route.routeKey(), uri.substring(uri.lastIndexOf(':') + 1));
        });
        Map<String, RouteSettings> limits = plans.getStage(s -> s.apiId(api).stageName("$default")).routeSettings();
        limits.forEach((route, limit) -> buckets.put(route, new Bucket(limit.throttlingBurstLimit(), limit.throttlingRateLimit(), clock)));
        routes = new Routes(plan.keySet());
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::visitor);
        server.start();
    }

    private void visitor(HttpExchange visitor) throws IOException {
        Answer answer = answer(visitor.getRequestMethod(), visitor.getRequestURI().getPath(),
                visitor.getRequestHeaders().getFirst("Authorization"));
        byte[] text = answer.text().getBytes(StandardCharsets.UTF_8);
        visitor.sendResponseHeaders(answer.status(), text.length);
        visitor.getResponseBody().write(text);
        visitor.close();
    }

    private Answer answer(String method, String path, String pass) {
        Optional<Visit> found = routes.find(method, path);
        if (found.isEmpty()) {
            return new Answer(404, "Not Found");
        }
        Visit visit = found.get();
        if (plan.get(visit.routeKey()).authorizationType() == AuthorizationType.CUSTOM) {
            if (pass == null) {
                return new Answer(401, "Unauthorized");
            }
            if (!passIsGood.test(pass)) {
                return new Answer(403, "Forbidden");
            }
        }
        Bucket bucket = buckets.get(visit.routeKey());
        if (bucket != null && !bucket.take()) {
            return new Answer(429, "Too Many Requests");
        }
        lastVisit = visit;
        passedOn++;
        try {
            return new Answer(200, craftsmen.get(craftsmanOf.get(visit.routeKey())).answer(visit));
        } catch (RuntimeException accident) {
            trouble = accident.getMessage();
            return new Answer(500, "Internal Server Error");
        }
    }

    int port() {
        return server.getAddress().getPort();
    }

    Visit lastVisit() {
        return lastVisit;
    }

    int passedOn() {
        return passedOn;
    }

    String trouble() {
        return trouble;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private record Answer(int status, String text) {
    }
}
