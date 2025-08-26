package dev.matswuuu.scp.lobby.twink.listener;

import dev.matswuuu.scp.lobby.twink.payload.ClientHardwarePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerHardwarePayloadListener implements PayloadListener<ClientHardwarePayload> {

    ClientHardwareService clientHardwareService;

    @Override
    public String getChannel() {
        return SCPChannel.CLIENT_INFO;
    }

    @Override
    public void onMessage(Player player, ClientHardwarePayload payload) {
        var playerId = player.getUniqueId();
        var data = payload.getHardware();
        clientHardwareService.saveClientData(playerId, data);
    }

}
