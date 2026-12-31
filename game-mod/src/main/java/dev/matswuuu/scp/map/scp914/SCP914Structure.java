package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.scp.map.scp914.element.SCP914StructureControlElement;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class SCP914Structure {

    SCP914StructureControlElement controlElement;

    @NonFinal
    SCP914State state;

    public SCP914Structure(SCP914StructureControlElement controlElement) {
        this.controlElement = controlElement;
        WorldContext.add(controlElement);
        setState(SCP914State.WAITING);
    }

    public void setState(SCP914State state) {
        this.state = state;
        controlElement.setState(state);
    }

}
