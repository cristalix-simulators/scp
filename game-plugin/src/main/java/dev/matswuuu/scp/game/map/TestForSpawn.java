package dev.matswuuu.scp.game.map;

import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.sidetextview.data.SideText;
import gg.cristalix.wada.math.Relative;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestForSpawn {

    GameMapService gameMapService;
    Wada wada;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        for (var player : Bukkit.getOnlinePlayers()) {
//            var s = gameMapService.getScheme(player);
//            System.out.println(s);
//
//            if (s == null) {
//                wada.getSideTextView().removeAll(player);
//            } else {
//                var sideText = SideText.builder()
//                        .relative(Relative.TOP_RIGHT)
//                        .text(s)
//                        .build();
//                wada.getSideTextView().show(sideText, player);
//            }
        }
    }

}
