package dev.matswuuu.scp.item.weapon.grenade.listener;

import dev.matswuuu.scp.player.PlayerManager;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlashGrenadeExplodeMessageListener implements MessageListener<AdvancedByteBuf> {

    PlayerManager playerManager;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.FLASH_GRENADE_EXPLODE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val displayTime = object.readLong() * 1_000;
        playerManager.setConfused(System.currentTimeMillis() + displayTime);
    }

}
