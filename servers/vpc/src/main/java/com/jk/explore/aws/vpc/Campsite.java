package com.jk.explore.aws.vpc;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.Ec2Exception;
import software.amazon.awssdk.services.ec2.model.IpPermission;
import software.amazon.awssdk.services.ec2.model.RuleAction;

/** A campsite: a meadow by the road, a quiet wood behind it, and rules about who may walk where. */
public final class Campsite {

    private static final String EVERYBODY = "0.0.0.0/0";
    private static final String HIKER = "203.0.113.7";      // Somebody out on the road. This address is reserved for examples.
    private static final String KIOSK = "10.0.1.20";
    private static final String KITCHEN = "10.0.2.30";

    private final Story story = new Story();
    private final Ec2Client land;
    private final Guide guide;

    private Campsite(Ec2Client land) {
        this.land = land;
        this.guide = new Guide(land);
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        try (LocalCloud cloud = new LocalCloud(); Ec2Client land = cloud.client(Ec2Client.builder(), Region.EU_WEST_1)) {
            return new Campsite(land).tell();
        }
    }

    private String tell() {
        story.moment("A PIECE OF LAND OF YOUR OWN");
        String site = land.createVpc(v -> v.cidrBlock("10.0.0.0/16")).vpc().vpcId();
        String meadow = subnet(site, "10.0.1.0/24");
        String wood = subnet(site, "10.0.2.0/24");
        story.say("a campsite with a meadow and a wood, pitches on the meadow: "
                + land.describeSubnets(s -> s.subnetIds(meadow)).subnets().getFirst().availableIpAddressCount());
        story.say("one more field, right across the meadow: " + overlapping(site));

        story.moment("THE ROAD TO THE OUTSIDE");
        story.say("from the meadow to the road: " + guide.way(meadow, HIKER));
        String gate = land.createInternetGateway(g -> { }).internetGateway().internetGatewayId();
        land.attachInternetGateway(a -> a.vpcId(site).internetGatewayId(gate));
        story.say("a gate is built, but there is no signpost yet: " + guide.way(meadow, HIKER));
        String signs = signposts(site, meadow);
        land.createRoute(r -> r.routeTableId(signs).destinationCidrBlock(EVERYBODY).gatewayId(gate));
        story.say("with a signpost: " + guide.way(meadow, HIKER));
        story.say("from the wood:   " + guide.way(wood, HIKER));
        story.say("from the kiosk to the kitchen in the wood: " + guide.way(meadow, KITCHEN));

        story.moment("A HATCH THAT ONLY OPENS OUTWARDS");
        String address = land.allocateAddress(a -> { }).allocationId();
        String hatch = land.createNatGateway(n -> n.subnetId(meadow).allocationId(address)).natGateway().natGatewayId();
        String woodSigns = signposts(site, wood);
        land.createRoute(r -> r.routeTableId(woodSigns).destinationCidrBlock(EVERYBODY).natGatewayId(hatch));
        story.say("the kitchen orders bread from outside: " + guide.way(wood, HIKER));
        story.say("somebody outside walks straight into the wood: " + (guide.canBeVisited(wood) ? "possible" : "no way in"));

        story.moment("WHO MAY KNOCK AT WHICH TENT");
        String kiosk = rules(site, "kiosk");
        String kitchen = rules(site, "kitchen");
        land.authorizeSecurityGroupIngress(r -> r.groupId(kiosk).ipPermissions(door(443).ipRanges(i -> i.cidrIp(EVERYBODY)).build()));
        land.authorizeSecurityGroupIngress(r -> r.groupId(kitchen).ipPermissions(door(5432).userIdGroupPairs(g -> g.groupId(kiosk)).build()));
        story.say("a hiker at the counter of the kiosk (443):   " + guide.opens(kiosk, 443, HIKER, null));
        story.say("a hiker at the back door of the kiosk (22):  " + guide.opens(kiosk, 22, HIKER, null));
        story.say("the kiosk at the hatch of the kitchen (5432): " + guide.opens(kitchen, 5432, KIOSK, kiosk));
        story.say("another tent on the meadow tries the same:    " + guide.opens(kitchen, 5432, "10.0.1.66", null));

        story.moment("A FENCE ROUND THE WHOLE WOOD");
        String fence = land.createNetworkAcl(n -> n.vpcId(site)).networkAcl().networkAclId();
        fence(fence, 100, false, EVERYBODY, RuleAction.ALLOW);
        fence(fence, 90, false, "10.0.1.66/32", RuleAction.DENY);
        story.say("the kiosk goes in: " + guide.passes(fence, false, KIOSK) + ", the loud neighbour: " + guide.passes(fence, false, "10.0.1.66"));
        story.say("and the answer to the kiosk comes out again: " + guide.passes(fence, true, KIOSK));
        fence(fence, 100, true, EVERYBODY, RuleAction.ALLOW);
        story.say("the fence has to be told that as well: " + guide.passes(fence, true, KIOSK));
        return story.text();
    }

    private String subnet(String site, String addresses) {
        return land.createSubnet(s -> s.vpcId(site).cidrBlock(addresses)).subnet().subnetId();
    }

    private String overlapping(String site) {
        try {
            subnet(site, "10.0.1.128/25");
            return "accepted";
        } catch (Ec2Exception conflict) {
            return "refused, that land is taken";
        }
    }

    private String signposts(String site, String field) {
        String table = land.createRouteTable(t -> t.vpcId(site)).routeTable().routeTableId();
        land.associateRouteTable(a -> a.routeTableId(table).subnetId(field));
        return table;
    }

    private String rules(String site, String tent) {
        return land.createSecurityGroup(g -> g.vpcId(site).groupName(tent).description("who may knock at the " + tent)).groupId();
    }

    private static IpPermission.Builder door(int port) {
        return IpPermission.builder().ipProtocol("tcp").fromPort(port).toPort(port);
    }

    private void fence(String fence, int number, boolean outwards, String who, RuleAction action) {
        land.createNetworkAclEntry(e -> e.networkAclId(fence).ruleNumber(number).egress(outwards).protocol("-1").cidrBlock(who).ruleAction(action));
    }
}
