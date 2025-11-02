package dev.matswuuu.scp.lobby.guide;

import dev.matswuuu.guide.GuideService;
import dev.matswuuu.guide.GuideState;
import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCPGuideService {

    Wada wada;

    @NonFinal
    FlexibleNPC npc;

    @PostConstruct
    public void init() {
        npc = (FlexibleNPC) wada.getWorldObjectManager().findObjectByKey(Guide.DEFAULT_NPC);
    }

    public void showDefault(Player player) {
        npc.addWhoCanView(player);
    }

    public void removeDefault(Player player) {
        npc.removeWhoCanView(player);
    }

}
