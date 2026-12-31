package dev.matswuuu.simulator.util;

import dev.matswuuu.simulator.LootBoxReward;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtils {

    private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();

    public static double nextDouble(double min, double max) {
        return RANDOM.nextDouble(min, max);
    }

    public static <T> T getRandom(Collection<T> collection) {
        int index = RANDOM.nextInt(collection.size());
        return collection instanceof List ?
                ((List<T>) collection).get(index) : new ArrayList<>(collection).get(index);
    }

    public static LootBoxReward getRealisticRandom(Collection<LootBoxReward> collection) {
        NavigableMap<Double, LootBoxReward> objects = new TreeMap<>();
        double sum = 0.0;

        for (LootBoxReward value : collection) {
            double probability = value.getProbability();
            if (probability > 0) {
                objects.put(sum, value);
                sum += probability;
            }
        }

        double index = RANDOM.nextDouble(sum);
        Map.Entry<Double, LootBoxReward> entry = objects.floorEntry(index);

        if (entry != null) {
            return entry.getValue();
        } else {
            return objects.higherEntry(0.0).getValue();
        }
    }

}
