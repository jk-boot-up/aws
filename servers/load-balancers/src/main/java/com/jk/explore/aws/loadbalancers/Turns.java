package com.jk.explore.aws.loadbalancers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

/** Whose turn is it? Everybody collects points according to their weight. Whoever has most is next, and pays with the sum of all. */
final class Turns<T> {

    private final Map<T, Integer> points = new HashMap<>();

    synchronized T next(List<T> all, ToIntFunction<T> weight) {
        int sum = 0;
        T best = null;
        for (T one : all) {
            points.merge(one, weight.applyAsInt(one), Integer::sum);
            sum += weight.applyAsInt(one);
            if (best == null || points.get(one) > points.get(best)) {
                best = one;
            }
        }
        points.merge(best, -sum, Integer::sum);
        return best;
    }
}
