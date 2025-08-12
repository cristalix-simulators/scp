package dev.matswuuu.scp.game.player.listener.toast;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import dev.matswuuu.sprukkit.util.I18n;
import gg.cristalix.wada.component.alert.builder.ToastMessageBuilder;
import gg.cristalix.wada.component.alert.data.ToastMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.tab.ITabService;
import gg.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitArenaToastMessageEventListener
        implements BukkitEventListener<PlayerQuitArenaEvent<SprukkitArena>> {

    ITabService tabService;
    Wada wada;

    @SneakyThrows
    @Override
    public void onEvent(PlayerQuitArenaEvent<SprukkitArena> event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var arena = event.getArena();
        var arenaPlayers = arena.getPlayers();

        tabService.getTabView(playerId).getFormattedComponent(playerId).thenAccept(component -> {
            var current = arenaPlayers.size();
            var max = arena.getData().getInfo().getMaxPlayers();
            var count = I18n.of(SCPi18n.SCP_GAME_TIMER_PLAYERS_COUNT, current, max);

//            var message = ToastMessageBuilder.create()
//                    .withTranslationKey(SCPi18n.SCP_GAME_TIMER_PLAYER_QUIT)
//                    .addArgument("%head%" + component.toLegacyText(), count)
//                    .addHead("%head%", player.getUniqueId())
//                    .build();
//
//            wada.getAlertManager().sendToastMessage(arenaPlayers, message);
        });
    }

}
