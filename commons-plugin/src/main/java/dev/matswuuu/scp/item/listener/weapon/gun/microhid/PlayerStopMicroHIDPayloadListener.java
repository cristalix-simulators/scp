package dev.matswuuu.scp.item.listener.weapon.gun.microhid;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.scp.item.service.weapon.gun.MicroHIDManager;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerStopMicroHIDPayloadListener
        implements PayloadListener<Void> {

    MicroHIDManager microHIDManager;

    @Override
    public String getChannel() {
        return SCPChannel.MICRO_HID_STOP;
    }

    @Override
    public void onMessage(Player player, Void message) {
        microHIDManager.stopMicroHID(player);
    }

}
