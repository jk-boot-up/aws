package com.jk.explore.aws.apigateway;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.apigatewayv2.ApiGatewayV2Client;
import software.amazon.awssdk.services.apigatewayv2.model.AuthorizationType;
import software.amazon.awssdk.services.apigatewayv2.model.AuthorizerType;
import software.amazon.awssdk.services.apigatewayv2.model.IntegrationType;
import software.amazon.awssdk.services.apigatewayv2.model.ProtocolType;
import software.amazon.awssdk.services.apigatewayv2.model.RouteSettings;

/** A castle with one gate. Behind it live craftsmen, and none of them ever stands at the road. */
public final class CastleGate {

    private CastleGate() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        AtomicLong clock = new AtomicLong();
        Map<String, Craftsman> craftsmen = Map.of(
                "smith", visit -> "a horseshoe for " + visit.pathParameters().get("name"),
                "baker", visit -> "a warm loaf",
                "potter", visit -> {
                    throw new IllegalStateException("the kiln in cellar 4 has burst");
                },
                "treasurer", visit -> "the crown, please do not touch");
        try (LocalCloud cloud = new LocalCloud();
                ApiGatewayV2Client plans = cloud.client(ApiGatewayV2Client.builder(), Region.EU_WEST_1)) {
            String castle = plan(plans);
            try (Gate gate = new Gate(plans, castle, craftsmen, "a gold pass"::equals, clock::get); Road road = new Road(gate.port())) {
                story.moment("ONE GATE FOR THE WHOLE CASTLE");
                story.say("GET /smith/Ada -> " + road.ask("GET", "/smith/Ada"));
                story.say("GET /bread     -> " + road.ask("GET", "/bread"));
                story.say("two craftsmen, but the visitor knows only one address");

                story.moment("NOBODY OF THAT NAME");
                story.say("GET /dragon    -> " + road.ask("GET", "/dragon"));
                story.say("POST /bread    -> " + road.ask("POST", "/bread"));
                story.say("visitors the craftsmen had to look at: " + gate.passedOn());

                story.moment("A NOTE FOR THE CRAFTSMAN");
                Visit note = gate.lastVisit();
                story.say("the gatekeeper wrote down for the last one: " + note.routeKey());
                road.ask("GET", "/smith/Carl");
                story.say("and for the smith: " + gate.lastVisit().routeKey() + ", " + gate.lastVisit().pathParameters());

                story.moment("ONLY WITH A PASS");
                story.say("GET /treasure, no pass     -> " + road.ask("GET", "/treasure"));
                story.say("GET /treasure, a paper hat -> " + road.ask("GET", "/treasure", "a paper hat"));
                story.say("GET /treasure, a gold pass -> " + road.ask("GET", "/treasure", "a gold pass"));

                story.moment("A WHOLE COACH FULL OF GUESTS");
                clock.addAndGet(60_000);
                List<String> coach = java.util.stream.IntStream.range(0, 5).mapToObj(guest -> road.ask("GET", "/bread")).toList();
                coach.forEach(answer -> story.say("GET /bread     -> " + answer));
                clock.addAndGet(2_000);
                story.say("two seconds later -> " + road.ask("GET", "/bread"));

                story.moment("A CRAFTSMAN HAS A BAD DAY");
                story.say("GET /pots      -> " + road.ask("GET", "/pots"));
                story.say("in the castle's own book: " + gate.trouble());
            }
        }
        return story.text();
    }

    /** What a gate should do. This is the part that is the same at AWS. */
    private static String plan(ApiGatewayV2Client plans) {
        String castle = plans.createApi(a -> a.name("castle").protocolType(ProtocolType.HTTP)).apiId();
        String passes = plans.createAuthorizer(a -> a.apiId(castle).name("passes").authorizerType(AuthorizerType.REQUEST)
                .identitySource("$request.header.Authorization").authorizerPayloadFormatVersion("2.0").enableSimpleResponses(true)
                .authorizerUri(function("passes"))).authorizerId();
        route(plans, castle, "GET /smith/{name}", "smith");
        route(plans, castle, "GET /bread", "baker");
        route(plans, castle, "GET /pots", "potter");
        route(plans, castle, "GET /treasure", "treasurer", passes);
        plans.createStage(s -> s.apiId(castle).stageName("$default").autoDeploy(true)
                .routeSettings(Map.of("GET /bread", RouteSettings.builder().throttlingBurstLimit(3).throttlingRateLimit(1.0).build())));
        return castle;
    }

    private static void route(ApiGatewayV2Client plans, String castle, String routeKey, String craftsman) {
        route(plans, castle, routeKey, craftsman, null);
    }

    private static void route(ApiGatewayV2Client plans, String castle, String routeKey, String craftsman, String authorizer) {
        String integration = plans.createIntegration(i -> i.apiId(castle).integrationType(IntegrationType.AWS_PROXY)
                .integrationUri(function(craftsman)).payloadFormatVersion("2.0")).integrationId();
        plans.createRoute(r -> r.apiId(castle).routeKey(routeKey).target("integrations/" + integration).authorizerId(authorizer)
                .authorizationType(authorizer == null ? AuthorizationType.NONE : AuthorizationType.CUSTOM));
    }

    private static String function(String name) {
        return "arn:aws:lambda:eu-west-1:123456789012:function:" + name;
    }
}
