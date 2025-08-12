package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.SCP914Structure;
import dev.matswuuu.scp.map.scp914.element.SCP914StructureControlElement;
import dev.matswuuu.scp.map.scp914.payload.SCP914AddStructure;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914AddStructurePayloadListener implements PayloadListener<SCP914AddStructure> {

    SCP914Manager scp914Manager;

    public V3 getPos(double[] pos) {
        return new V3(pos[0], pos[1], pos[2]);
    }

    @Override
    public Class<SCP914AddStructure> getObjectType() {
        return SCP914AddStructure.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.SCP_914_ADD;
    }

    @Override
    public void onMessageReceived(SCP914AddStructure payload) {
        val id = payload.getId();
        val control = payload.getControl();
        val structure = new SCP914Structure(
                new SCP914StructureControlElement(id, getPos(control.getPos()), control.getRotation())
        );
        scp914Manager.addStructure(id, structure);
    }

}
