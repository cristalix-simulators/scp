package dev.matswuuu.scp.game.map.scp914.listener;

import dev.matswuuu.scp.game.map.scp914.SCP914Manager;
import dev.matswuuu.scp.game.map.scp914.payload.SCP914StartPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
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
        var id = message.getId();
        var structure = scp914Manager.getStructure(id);
        scp914Manager.prepareMachine(structure);
    }

}
