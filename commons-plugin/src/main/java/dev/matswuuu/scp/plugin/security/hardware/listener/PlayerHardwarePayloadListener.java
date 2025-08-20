package dev.matswuuu.scp.plugin.security.hardware.listener;

import dev.matswuuu.scp.plugin.security.hardware.payload.ClientHardwarePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
public class PlayerHardwarePayloadListener implements PayloadListener<ClientHardwarePayload> {

    @Override
    public String getChannel() {
        return SCPChannel.CLIENT_INFO;
    }

    @Override
    public void onMessage(Player player, ClientHardwarePayload message) {
        System.out.println(message.getHardware());
    }

}
