package dev.matswuuu.scp.lobby.guide.listener;

import dev.matswuuu.guide.GuideService;
import dev.matswuuu.scp.lobby.guide.Guide;
import dev.matswuuu.scp.lobby.guide.SCPGuideService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.npc.configuration.FlexibleNpcProperties;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeGuideEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<SCPGamePlayer>> {

    GuideService guideService;
    SCPGuideService scpGuideService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<SCPGamePlayer> event) {
        var gamePlayer = event.getGamePlayer();
        if (guideService.isAvailable(gamePlayer, Guide.INTRODUCTION)) {
            guideService.startStage(gamePlayer, Guide.INTRODUCTION);
        } else if (guideService.hasSkippedGuide(gamePlayer)) {
            scpGuideService.showDefault(gamePlayer.getPlayer());
        }
    }

}
