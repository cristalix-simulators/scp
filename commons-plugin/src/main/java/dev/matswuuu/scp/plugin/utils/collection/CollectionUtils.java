package dev.matswuuu.scp.plugin.utils.collection;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.RandomUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@UtilityClass
public class CollectionUtils {

    public <T> List<T> getRandomElements(Collection<T> list, int n) {
        var copy = new ArrayList<>(list);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(n, copy.size()));
    }

    public <T> T getRandomElement(List<T> list) {
        return list.get(RandomUtils.nextInt(0, list.size()));
    }

    public <T> T getRandomElement(Collection<T> collection) {
        collection = collection instanceof List<T> ? collection : List.copyOf(collection);
        return getRandomElement((List<T>) collection);
    }

    public <T> T getRandomElement(T[] array) {
        return array[RandomUtils.nextInt(0, array.length)];
    }

}
