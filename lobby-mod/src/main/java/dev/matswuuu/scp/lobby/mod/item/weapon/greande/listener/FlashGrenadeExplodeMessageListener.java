package dev.matswuuu.scp.lobby.mod.item.weapon.greande.listener;

import dev.matswuuu.scp.lobby.mod.player.PlayerManager;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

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
        return "w2:crb_s";
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val displayTime = (long) object.skipBytes(1).readDouble() * 1_000; // Skipping bytes for correct reading
        playerManager.setConfused(System.currentTimeMillis() + displayTime);
    }

}
