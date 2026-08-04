package dev.matswuuu.sprukkit.util;

import com.google.common.collect.Lists;
import lombok.experimental.UtilityClass;
import org.springframework.core.ResolvableType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

@UtilityClass
public class GenericUtil {

    public List<? extends Class<?>> resolvableTypesToClasses(Collection<ResolvableType> resolvableTypes) {
        return resolvableTypes.stream().map(ResolvableType::toClass).toList();
    }

    public List<Class<?>> getAllGenericTypes(Class<?> superType, List<Class<?>> list, ResolvableType type) {
        if (superType == null) list.addAll(resolvableTypesToClasses(List.of(type.getGenerics())));

        for (var t : Lists.asList(type.getSuperType(), type.getInterfaces())) {
            if (t.toClass() == superType) continue;
            list.addAll(resolvableTypesToClasses(List.of(t.getGenerics()).reversed()));
            getAllGenericTypes(t.toClass(), list, t);
        }

        return new ArrayList<>(new LinkedHashSet<>(list));
    }

    public List<Class<?>> getAllGenericTypes(ResolvableType type) {
        return getAllGenericTypes(null, new ArrayList<>(), type);
    }

}
