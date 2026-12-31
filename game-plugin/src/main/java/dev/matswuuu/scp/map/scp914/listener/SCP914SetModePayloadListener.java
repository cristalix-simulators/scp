package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.payload.SCP914SetModePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914SetModePayloadListener
        implements PayloadListener<SCP914SetModePayload> {

    SCP914Manager scp914Manager;

    @Override
    public String getChannel() {
        return SCPChannel.SCP_914_SET_MODE;
    }

    @Override
    public void onMessage(Player player, SCP914SetModePayload message) {
        var structure = scp914Manager.getInteractableStructure(player, message.getId());
        if (structure == null) return;

        SCP914Mode mode;
        try {
            mode = message.getMode();
        } catch (IllegalArgumentException ignored) {
            return;
        }

        scp914Manager.setMode(structure, player, mode);
    }

}
