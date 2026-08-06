package dev.matswuuu.scp.jackson;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.introspect.AnnotatedMember;
import tools.jackson.databind.introspect.BeanPropertyDefinition;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class BackingFieldSerializerModifier extends ValueSerializerModifier {

    @Override
    public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                     BeanDescription.Supplier beanDesc,
                                                     List<BeanPropertyWriter> beanProperties) {

        BeanDescription description = beanDesc.get();

        Set<String> included = description.findProperties().stream()
                .filter(prop -> prop.hasField() || hasExplicitJsonProperty(prop))
                .map(BeanPropertyDefinition::getName)
                .collect(Collectors.toSet());

        beanProperties.removeIf(writer -> !included.contains(writer.getName()));
        return beanProperties;
    }

    private static boolean hasExplicitJsonProperty(BeanPropertyDefinition prop) {
        AnnotatedMember accessor = prop.getAccessor();
        if (accessor == null) {
            return false;
        }
        JsonProperty ann = accessor.getAnnotation(JsonProperty.class);
        return ann != null;
    }

}

