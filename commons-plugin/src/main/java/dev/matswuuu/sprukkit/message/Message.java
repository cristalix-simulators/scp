package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public class Message {

    AdvancedByteBuf byteBuf;
    Player player;

    public <T extends GamePlayer> T getGamePlayer() {
        return GamePlayerUtil.getGamePlayer(player);
    }

}
