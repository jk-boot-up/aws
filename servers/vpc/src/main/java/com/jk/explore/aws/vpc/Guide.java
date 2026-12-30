package com.jk.explore.aws.vpc;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.Filter;
import software.amazon.awssdk.services.ec2.model.NetworkAclEntry;
import software.amazon.awssdk.services.ec2.model.Route;
import software.amazon.awssdk.services.ec2.model.RouteTable;
import software.amazon.awssdk.services.ec2.model.RuleAction;

/**
 * Answers the question "who can reach whom?". The stand-in for AWS keeps signposts and rules, but moves no data.
 * So this class reads them, and decides in the way the documentation describes.
 */
final class Guide {

    private final Ec2Client land;

    Guide(Ec2Client land) {
        this.land = land;
    }

    /** Which way leads from this field to that address. The most exact signpost wins. */
    String way(String field, String address) {
        return signpost(field, address).map(route -> {
            if (route.natGatewayId() != null) {
                return "through the hatch";
            }
            return route.gatewayId().equals("local") ? "across the campsite" : "through the gate";
        }).orElse("no way");
    }

    /** Only a field whose signpost leads through the gate can be reached from outside. */
    boolean canBeVisited(String field) {
        return way(field, "203.0.113.7").equals("through the gate");
    }

    /** The rules of one tent (security group). What is not allowed is forbidden. The way back is always free. */
    String opens(String tent, int port, String visitor, String tentOfVisitor) {
        boolean allowed = land.describeSecurityGroups(g -> g.groupIds(tent)).securityGroups().getFirst().ipPermissions().stream()
                .filter(rule -> rule.fromPort() <= port && port <= rule.toPort())
                .anyMatch(rule -> rule.ipRanges().stream().anyMatch(range -> Addresses.contains(range.cidrIp(), visitor))
                        || rule.userIdGroupPairs().stream().anyMatch(group -> group.groupId().equals(tentOfVisitor)));
        return allowed ? "yes" : "no";
    }

    /** The fence round a whole field (network ACL). The rule with the lowest number that fits decides, and the way back counts too. */
    String passes(String fence, boolean outwards, String who) {
        return land.describeNetworkAcls(n -> n.networkAclIds(fence)).networkAcls().getFirst().entries().stream()
                .filter(rule -> rule.egress() == outwards && Addresses.contains(rule.cidrBlock(), who))
                .min(Comparator.comparing(NetworkAclEntry::ruleNumber))
                .filter(rule -> rule.ruleAction() == RuleAction.ALLOW).isPresent() ? "yes" : "no";
    }

    private Optional<Route> signpost(String field, String address) {
        List<RouteTable> own = land.describeRouteTables(t -> t.filters(filter("association.subnet-id", field))).routeTables();
        String site = land.describeSubnets(s -> s.subnetIds(field)).subnets().getFirst().vpcId();
        RouteTable table = own.isEmpty()
                ? land.describeRouteTables(t -> t.filters(filter("vpc-id", site), filter("association.main", "true"))).routeTables().getFirst()
                : own.getFirst();
        return table.routes().stream().filter(route -> Addresses.contains(route.destinationCidrBlock(), address))
                .max(Comparator.comparing(route -> Addresses.exactness(route.destinationCidrBlock())));
    }

    private static Filter filter(String name, String value) {
        return Filter.builder().name(name).values(value).build();
    }
}
