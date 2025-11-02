package dev.matswuuu.scp.lobby.guide.listener;

import dev.matswuuu.guide.GuideService;
import dev.matswuuu.guide.GuideState;
import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.lobby.guide.Guide;
import dev.matswuuu.scp.lobby.guide.SCPGuideService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.confimation.data.Confirmation;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractGuideDefaultEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    GuideService guideService;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (npc.getKey().equals(Guide.DEFAULT_NPC)) {
            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(event.getPlayer());
            guideService.askStartAgain(gamePlayer);
        }
    }

}
