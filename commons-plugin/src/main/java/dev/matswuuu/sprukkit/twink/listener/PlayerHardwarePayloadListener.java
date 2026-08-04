package dev.matswuuu.sprukkit.twink.listener;

import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.twink.payload.ClientHardwarePayload;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@ConditionalOnProperty("mongodb.hardware.enable")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerHardwarePayloadListener implements PayloadListener<ClientHardwarePayload> {

    ClientHardwareService clientHardwareService;

    @Override
    public String getChannel() {
        return "mtsw:info";
    }

    @Override
    public void onMessage(Player player, ClientHardwarePayload payload) {
        var playerId = player.getUniqueId();
        var data = payload.getHardware();
        clientHardwareService.saveClientData(playerId, data);
    }

}
