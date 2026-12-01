package net.ltxprogrammer.changed.util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.util.random.WeightedRandomList;

public class StreamUtil {
    public static <T> Stream<T> shuffledStream(List<T> list, RandomSource random) {
        if (list.isEmpty()) {
            return Stream.empty();
        } else if (list.size() == 1) {
            return Stream.of(list.get(0));
        } else if (list.size() == 2) {
            T first = Util.getRandom(list, random);
            return Stream.of(first, list.get((list.indexOf(first) + 1) % 2));
        } else {
            ArrayList<T> remaining = new ArrayList<>(list);
            return Stream.iterate(Util.getRandom(remaining, random), prev -> !remaining.isEmpty(), prev -> {
                remaining.remove(prev);
                if (remaining.isEmpty()) {
                    return null;
                } else {
                    return remaining.size() == 1 ? remaining.get(0) : Util.getRandom(remaining, random);
                }
            });
        }
    }

    public static <T extends WeightedEntry> Stream<T> weightedShuffledStream(List<T> list, RandomSource random) {
        return weightedShuffledStream(list, random, WeightedRandom.getTotalWeight(list));
    }

    public static <T extends WeightedEntry> Stream<T> weightedShuffledStream(WeightedRandomList<T> list, RandomSource random) {
        return weightedShuffledStream(list.unwrap(), random);
    }

    public static <T extends WeightedEntry> Stream<T> weightedShuffledStream(List<T> list, RandomSource random, int totalWeight) {
        if (!list.isEmpty() && totalWeight != 0) {
            if (list.size() == 1) {
                return Stream.of(list.get(0));
            } else if (list.size() == 2) {
                T first = WeightedRandom.getWeightedItem(list, random.nextInt(totalWeight)).orElseThrow();
                return Stream.of(first, list.get((list.indexOf(first) + 1) % 2));
            } else {
                ArrayList<T> remaining = new ArrayList<>(list);
                return Stream.iterate(
                    WeightedRandom.getWeightedItem(list, random.nextInt(totalWeight)).orElseThrow(),
                    prev -> !remaining.isEmpty(),
                    prev -> {
                        remaining.remove(prev);
                        if (remaining.isEmpty()) {
                            return null;
                        } else if (remaining.size() == 1) {
                            return remaining.get(0);
                        } else {
                            int remainingWeight = WeightedRandom.getTotalWeight(remaining);
                            return WeightedRandom.getWeightedItem(remaining, random.nextInt(remainingWeight)).orElseThrow();
                        }
                    }
                );
            }
        } else {
            return Stream.empty();
        }
    }
}
