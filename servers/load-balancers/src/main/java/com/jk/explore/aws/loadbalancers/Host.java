package com.jk.explore.aws.loadbalancers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import software.amazon.awssdk.services.elasticloadbalancingv2.ElasticLoadBalancingV2Client;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.Action;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.Rule;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetDescription;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetGroup;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetGroupTuple;

/**
 * This class plays the Application Load Balancer. The stand-in for AWS keeps the plan, but passes nobody on.
 * So the host reads the plan, asks the barbers whether they are well, and really leads the customers to them.
 */
final class Host implements AutoCloseable {

    private static final String SLIP = "AWSALB";    // The name that the real one uses for its cookie.

    private final ElasticLoadBalancingV2Client plans;
    private final String door;
    private final HttpServer server;
    private final ExecutorService hands = Executors.newCachedThreadPool();
    private final HttpClient http = HttpClient.newHttpClient();
    private final Map<TargetDescription, Health> health = new ConcurrentHashMap<>();
    private final Turns<TargetGroupTuple> groupTurns = new Turns<>();
    private final Turns<TargetDescription> chairTurns = new Turns<>();
    private final Map<String, Integer> ports;
    private volatile List<Rule> rules;
    private volatile Map<String, List<TargetDescription>> chairs;
    private volatile Map<String, TargetGroup> groups;

    Host(ElasticLoadBalancingV2Client plans, String door, List<Barber> barbers) throws IOException {
        this.ports = barbers.stream().collect(Collectors.toMap(Barber::address, Barber::port));
        this.plans = plans;
        this.door = door;
        readPlan();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", customer -> {
            try {
                customer(customer);
            } catch (RuntimeException mistake) {
                mistake.printStackTrace();
                customer.sendResponseHeaders(500, -1);
                customer.close();
            }
        });
        server.setExecutor(hands);
        server.start();
    }

    /** Rules in the order of their number, and the one without a number at the end. */
    void readPlan() {
        rules = plans.describeRules(r -> r.listenerArn(door)).rules().stream()
                .sorted(Comparator.comparing(rule -> rule.isDefault() ? Integer.MAX_VALUE : Integer.parseInt(rule.priority()))).toList();
        Map<String, TargetGroup> known = new ConcurrentHashMap<>();
        Map<String, List<TargetDescription>> found = new ConcurrentHashMap<>();
        plans.describeTargetGroups(g -> { }).targetGroups().forEach(group -> {
            known.put(group.targetGroupArn(), group);
            found.put(group.targetGroupArn(), plans.describeTargetHealth(h -> h.targetGroupArn(group.targetGroupArn()))
                    .targetHealthDescriptions().stream().map(one -> plain(one.target())).toList());
        });
        groups = known;
        chairs = found;
    }

    /** One round of health checks. At AWS this happens by itself, every few seconds. */
    void askEverybody() throws InterruptedException {
        for (Map.Entry<String, List<TargetDescription>> group : chairs.entrySet()) {
            TargetGroup plan = groups.get(group.getKey());
            for (TargetDescription chair : group.getValue()) {
                boolean well;
                try {
                    well = http.send(HttpRequest.newBuilder(address(chair, plan.healthCheckPath())).timeout(Duration.ofSeconds(5)).build(), BodyHandlers.discarding()).statusCode() == 200;
                } catch (IOException noAnswer) {
                    well = false;
                }
                health.computeIfAbsent(chair, c -> new Health(plan.healthyThresholdCount(), plan.unhealthyThresholdCount())).answered(well);
            }
        }
    }

    boolean sendsTo(Barber barber) {
        return isHealthy(plain(barber.target()));
    }

    /** The slip of paper that leads back to this barber. The real one is encrypted. */
    String slipFor(Barber barber) {
        return SLIP + "=" + barber.address();
    }

    int port() {
        return server.getAddress().getPort();
    }

    private void customer(HttpExchange customer) throws IOException {
        String path = customer.getRequestURI().getPath();
        List<TargetDescription> all = chairs.get(group(path));
        TargetDescription chair = chair(all, customer.getRequestHeaders().getFirst("Cookie"));
        try {
            HttpResponse<byte[]> answer = http.send(HttpRequest.newBuilder(address(chair, path)).build(), BodyHandlers.ofByteArray());
            customer.getResponseHeaders().add("Set-Cookie", SLIP + "=" + chair.id());
            customer.sendResponseHeaders(answer.statusCode(), answer.body().length);
            customer.getResponseBody().write(answer.body());
        } catch (IOException nobodyThere) {
            customer.sendResponseHeaders(502, -1);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        } finally {
            customer.close();
        }
    }

    private String group(String path) {
        Action action = rules.stream().filter(rule -> rule.isDefault() || rule.conditions().stream()
                .anyMatch(c -> c.pathPatternConfig().values().stream().anyMatch(pattern -> fits(pattern, path)))).findFirst().orElseThrow().actions().getFirst();
        if (action.forwardConfig() == null || action.forwardConfig().targetGroups().isEmpty()) {
            return action.targetGroupArn();
        }
        return groupTurns.next(action.forwardConfig().targetGroups(), TargetGroupTuple::weight).targetGroupArn();
    }

    /** When nobody is well, everybody gets customers: perhaps it is only the question that does not work. */
    private TargetDescription chair(List<TargetDescription> all, String slip) {
        List<TargetDescription> well = all.stream().filter(this::isHealthy).toList();
        List<TargetDescription> possible = well.isEmpty() ? all : well;
        return possible.stream().filter(chair -> (SLIP + "=" + chair.id()).equals(slip)).findFirst()
                .orElseGet(() -> chairTurns.next(possible, chair -> 1));
    }

    private boolean isHealthy(TargetDescription chair) {
        return !health.containsKey(chair) || health.get(chair).healthy();
    }

    private static boolean fits(String pattern, String path) {
        return pattern.endsWith("*") ? path.startsWith(pattern.substring(0, pattern.length() - 1)) : path.equals(pattern);
    }

    private static TargetDescription plain(TargetDescription target) {
        return TargetDescription.builder().id(target.id()).port(target.port()).build();
    }

    private URI address(TargetDescription chair, String path) {
        return URI.create("http://127.0.0.1:" + ports.get(chair.id()) + path);
    }

    @Override
    public void close() {
        server.stop(0);
        hands.shutdownNow();
        http.close();
    }
}
