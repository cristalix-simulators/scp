package dev.matswuuu.sprukkit.guide.mixin;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.guide.requirement.BooleanRequirement;
import dev.matswuuu.guide.requirement.NumberRequirement;
import dev.matswuuu.guide.requirement.StageRequirement;
import dev.matswuuu.guide.requirement.ZoneRequirement;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BooleanRequirement.class, name = "boolean"),
        @JsonSubTypes.Type(value = NumberRequirement.class, name = "number"),
        @JsonSubTypes.Type(value = ZoneRequirement.class, name = "zone")
})
@JsonMixin(StageRequirement.class)
public class StageRequirementMixin {
}
