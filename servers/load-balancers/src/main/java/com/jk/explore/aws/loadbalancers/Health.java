package com.jk.explore.aws.loadbalancers;

/** What the host thinks of a barber. One bad answer is not enough to change it, and one good answer neither. */
final class Health {

    private final int goodNeeded;
    private final int badNeeded;
    private boolean healthy = true;
    private int against;

    Health(int goodNeeded, int badNeeded) {
        this.goodNeeded = goodNeeded;
        this.badNeeded = badNeeded;
    }

    synchronized void answered(boolean well) {
        against = well == healthy ? 0 : against + 1;
        if (against >= (healthy ? badNeeded : goodNeeded)) {
            healthy = !healthy;
            against = 0;
        }
    }

    synchronized boolean healthy() {
        return healthy;
    }
}
