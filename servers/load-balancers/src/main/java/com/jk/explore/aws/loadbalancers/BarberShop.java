package com.jk.explore.aws.loadbalancers;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.elasticloadbalancingv2.ElasticLoadBalancingV2Client;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.Action;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.ActionTypeEnum;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.LoadBalancer;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.ProtocolEnum;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.RuleCondition;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetGroupTuple;
import software.amazon.awssdk.services.elasticloadbalancingv2.model.TargetTypeEnum;

/** A big barber shop. Nobody walks to a chair alone: at the door stands a host who knows which one is free. */
public final class BarberShop {

    private final Story story = new Story();
    private final ElasticLoadBalancingV2Client plans;
    private final Ec2Client land;

    private BarberShop(ElasticLoadBalancingV2Client plans, Ec2Client land) {
        this.plans = plans;
        this.land = land;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud();
                ElasticLoadBalancingV2Client plans = cloud.client(ElasticLoadBalancingV2Client.builder(), Region.EU_WEST_1);
                Ec2Client land = cloud.client(Ec2Client.builder(), Region.EU_WEST_1);
                Barber anna = new Barber("Anna", "10.0.1.11"); Barber bert = new Barber("Bert", "10.0.1.12"); Barber cora = new Barber("Cora", "10.0.1.13");
                Barber dino = new Barber("Dino", "10.0.1.14"); Barber emma = new Barber("Emma", "10.0.1.15")) {
            return new BarberShop(plans, land).tell(anna, bert, cora, dino, emma);
        }
    }

    private String tell(Barber anna, Barber bert, Barber cora, Barber dino, Barber emma) throws Exception {
        String site = land.createVpc(v -> v.cidrBlock("10.0.0.0/16")).vpc().vpcId();
        String hall = group(site, "hall", anna, bert, cora);
        String upstairs = group(site, "upstairs", dino);
        String trial = group(site, "trial", emma);
        String door = door(site, hall);
        rule(door, 10, "/kids*", TargetGroupTuple.builder().targetGroupArn(upstairs).weight(1).build());
        rule(door, 20, "/beard", TargetGroupTuple.builder().targetGroupArn(hall).weight(9).build(),
                TargetGroupTuple.builder().targetGroupArn(trial).weight(1).build());

        try (Host host = new Host(plans, door, List.of(anna, bert, cora, dino, emma)); Customers customers = new Customers(host.port())) {
            story.moment("ONE DOOR, THREE CHAIRS");
            story.say("six customers come in: " + count(customers, "/haircut", 6));

            story.moment("A BARBER FEELS ILL");
            bert.feels(false);
            host.askEverybody();
            story.say("Bert does not answer well once, does he still get customers: " + host.sendsTo(bert));
            host.askEverybody();
            story.say("twice in a row, does he still get customers: " + host.sendsTo(bert) + ", six customers: " + count(customers, "/haircut", 6));
            bert.feels(true);
            host.askEverybody();
            host.askEverybody();
            story.say("he answers well twice, and is back: " + count(customers, "/haircut", 6));

            story.moment("CHILDREN GO UPSTAIRS");
            story.say("/kids/first-haircut: " + customers.visit("/kids/first-haircut"));
            story.say("/haircut:            " + customers.visit("/haircut"));

            story.moment("A NEW BARBER ON TRIAL");
            Map<String, Long> beards = count(customers, "/beard", 100);
            story.say("a hundred beards, Emma gets: " + beards.get("Emma") + ", the others: " + (100 - beards.get("Emma")));

            story.moment("THE SAME CHAIR AS LAST TIME");
            String first = customers.visit("/haircut");
            String slip = customers.lastSlip();
            List<String> again = IntStream.range(0, 4).mapToObj(n -> customers.visit("/haircut", slip)).distinct().toList();
            story.say("a customer with a slip of paper, four more visits, always the same barber: " + again.equals(List.of(first)));

            story.moment("NOBODY LEAVES HALF SHAVED");
            cora.worksSlowly();
            String coraSlip = host.slipFor(cora);
            CompletableFuture<String> shave = CompletableFuture.supplyAsync(() -> customers.visit("/haircut", coraSlip));
            cora.waitUntilBusy();
            plans.deregisterTargets(d -> d.targetGroupArn(hall).targets(cora.target()));
            host.readPlan();
            story.say("Cora goes home, new customers: " + count(customers, "/haircut", 6));
            cora.finish();
            story.say("the customer in her chair was finished by: " + shave.join());
        }
        return story.text();
    }

    private String group(String site, String name, Barber... barbers) {
        String group = plans.createTargetGroup(g -> g.name(name).vpcId(site).protocol(ProtocolEnum.HTTP).port(80).targetType(TargetTypeEnum.IP)
                .healthCheckPath("/are-you-well").healthyThresholdCount(2).unhealthyThresholdCount(2)).targetGroups().getFirst().targetGroupArn();
        plans.registerTargets(r -> r.targetGroupArn(group).targets(java.util.Arrays.stream(barbers).map(Barber::target).toList()));
        return group;
    }

    /** The door has to be in two zones, or it is no use when one of them has a power cut. */
    private String door(String site, String hall) {
        String east = land.createSubnet(s -> s.vpcId(site).cidrBlock("10.0.1.0/24").availabilityZone("eu-west-1a")).subnet().subnetId();
        String west = land.createSubnet(s -> s.vpcId(site).cidrBlock("10.0.2.0/24").availabilityZone("eu-west-1b")).subnet().subnetId();
        LoadBalancer shop = plans.createLoadBalancer(l -> l.name("barber-shop").subnets(east, west)).loadBalancers().getFirst();
        return plans.createListener(l -> l.loadBalancerArn(shop.loadBalancerArn()).protocol(ProtocolEnum.HTTP).port(80)
                .defaultActions(Action.builder().type(ActionTypeEnum.FORWARD).targetGroupArn(hall).build())).listeners().getFirst().listenerArn();
    }

    private void rule(String door, int number, String path, TargetGroupTuple... groups) {
        plans.createRule(r -> r.listenerArn(door).priority(number)
                .conditions(RuleCondition.builder().field("path-pattern").pathPatternConfig(p -> p.values(path)).build())
                .actions(Action.builder().type(ActionTypeEnum.FORWARD).forwardConfig(f -> f.targetGroups(groups)).build()));
    }

    private static Map<String, Long> count(Customers customers, String wish, int visits) {
        Map<String, Long> served = new TreeMap<>();
        IntStream.range(0, visits).forEach(n -> served.merge(customers.visit(wish), 1L, Long::sum));
        return served;
    }
}
