package dev.matswuuu.sprukkit.sound;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayOutNamedSoundEffect;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSendPacketSoundEventListener
        implements BukkitEventListener<AsyncGamePlayerSendPacketEvent<PacketPlayOutNamedSoundEffect>> {

    SoundService soundService;

    @Override
    public void onEvent(AsyncGamePlayerSendPacketEvent<PacketPlayOutNamedSoundEffect> event) {
        var packet = event.getPacket();
        var sound = packet.a.b.b;
        if (soundService.isDisabled(sound)) {
            packet.f = 0;
        }
    }

}
