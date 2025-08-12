package dev.matswuuu.scp.game.map.annotation;

import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface StructureType {

    // Target structure class that uses annotated scheme
    @SuppressWarnings("rawtypes")
    Class<? extends MapStructure> value();

}
