package dev.matswuuu.scp.game.player.listener.toast;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.tab.ITabService;
import gg.cristalix.wada.Wada;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenaToastMessageEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SprukkitArena>> {

    GameService gameService;
    ITabService tabService;
    Wada wada;

    @SneakyThrows
    @Override
    public void onEvent(PlayerJoinArenaEvent<SprukkitArena> event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var arena = (GameSCPArena) event.getArena();
        var arenaPlayers = arena.getPlayers();

        gameService.updateLoadingState(arena, Set.of(player));

        tabService.getTabView(playerId).getFormattedComponent(playerId).thenAccept(component -> {
            var current = arenaPlayers.size();
            var max = arena.getData().getInfo().getMaxPlayers();
            var count = I18n.of(SCPi18n.SCP_GAME_TIMER_PLAYERS_COUNT, current, max);

//            var message = ToastMessageBuilder.create()
//                    .withTranslationKey(SCPi18n.SCP_GAME_TIMER_PLAYER_JOIN)
//                    .addArgument("%head%" + component.toLegacyText(), count)
//                    .addHead("%head%", player.getUniqueId())
//                    .build();
//            wada.getAlertManager().sendToastMessage(arenaPlayers, message);
        });
    }

}
