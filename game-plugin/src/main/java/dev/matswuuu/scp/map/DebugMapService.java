package dev.matswuuu.scp.map;

import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DebugMapService {

    GameSCPMapService gameMapService;
    Wada wada;

//    @BukkitSync
//    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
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
