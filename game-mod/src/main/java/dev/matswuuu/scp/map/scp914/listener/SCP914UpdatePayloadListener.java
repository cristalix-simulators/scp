package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.payload.SCP914UpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914UpdatePayloadListener implements PayloadListener<SCP914UpdatePayload> {

    SCP914Manager scp914Manager;

    @Override
    public Class<SCP914UpdatePayload> getObjectType() {
        return SCP914UpdatePayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.SCP_914_UPDATE;
    }

    @Override
    public void onMessageReceived(SCP914UpdatePayload payload) {
        val id = payload.getId();
        val state = payload.getState();
        val structure = scp914Manager.getStructure(id);
        structure.setState(state);
    }

}
