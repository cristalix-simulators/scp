package dev.matswuuu.scp.game.wada;

import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.wada.WadaCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;

@Configuration
public class SCPGameWadaConfiguration {

    @Bean
    public WadaCustomizer endScreenCustomizer(ITransferService transferService,
                                              SprukkitArenaController<SprukkitArena> arenaController) {
        return wada -> {
            var endScreenManager = wada.getEndScreenManager();
            endScreenManager.onPlayMoreButton(player -> {
                var arena = arenaController.getArenaByPlayer(player.getUniqueId());
                assert arena != null;

                var arenaInfo = arena.getData().getInfo();
                var name = arenaInfo.getName();
                var type = arenaInfo.getType();
                var lobby = arena.getLobbyRealm();

                var metadata = Map.of(
                        MetadataKey.TARGET_QUEUE_NAME, name,
                        MetadataKey.TARGET_QUEUE_TYPE, type
                );
                transferService.transfer(player.getUniqueId(), lobby, metadata);
            });
            endScreenManager.onLeaveButton(player -> {
                var arena = arenaController.getArenaByPlayer(player.getUniqueId());
                assert arena != null;
                var lobby = arena.getLobbyRealm();
                transferService.transfer(player.getUniqueId(), lobby);
            });
        };
    }

}
