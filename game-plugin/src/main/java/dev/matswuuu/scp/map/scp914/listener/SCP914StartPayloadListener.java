package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.payload.SCP914StartPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914StartPayloadListener implements PayloadListener<SCP914StartPayload> {

    SCP914Manager scp914Manager;

    @Override
    public String getChannel() {
        return SCPChannel.SCP_914_START;
    }

    @Override
    public void onMessage(Player player, SCP914StartPayload message) {
        var structure = scp914Manager.getInteractableStructure(player, message.getId());
        if (structure == null) return;
        scp914Manager.prepareMachine(structure);
    }

}
