package com.jk.explore.aws.cloudfront;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import software.amazon.awssdk.services.route53.Route53Client;
import software.amazon.awssdk.services.route53.model.ResourceRecordSet;
import software.amazon.awssdk.services.route53.model.ResourceRecordSetFailover;

/**
 * This class plays the part of Route 53 that answers questions. The stand-in keeps the signs, but nobody can ask it for the way.
 * So the sign post reads them, and answers as the documentation describes.
 */
final class SignPost {

    private final Route53Client signs;
    private final String zone;
    private final Set<String> ill = new HashSet<>();

    SignPost(Route53Client signs, String zone) {
        this.signs = signs;
        this.zone = zone;
    }

    void isIll(String address) {
        ill.add(address);
    }

    String whereIs(String name) {
        List<ResourceRecordSet> all = signsFor(name);
        String first = address(all, ResourceRecordSetFailover.PRIMARY);
        String second = address(all, ResourceRecordSetFailover.SECONDARY);
        return choose(first, second, ill);
    }

    /** The second one only counts when the first one is ill. When both are, it is the first one again. */
    static String choose(String first, String second, Set<String> ill) {
        return ill.contains(first) && !ill.contains(second) ? second : first;
    }

    long remembered(String name) {
        return signsFor(name).getFirst().ttl();
    }

    private List<ResourceRecordSet> signsFor(String name) {
        return signs.listResourceRecordSets(l -> l.hostedZoneId(zone)).resourceRecordSets().stream()
                .filter(sign -> sign.name().equals(name) && sign.failover() != null).toList();
    }

    private static String address(List<ResourceRecordSet> all, ResourceRecordSetFailover rank) {
        return all.stream().filter(sign -> sign.failover() == rank).findFirst().orElseThrow().resourceRecords().getFirst().value();
    }
}
