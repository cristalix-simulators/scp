package dev.matswuuu.scp.wada;

import dev.matswuuu.scp.util.MetadataKey;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;

public class SCPGameWadaConfiguration {

//    @Bean
//    public WadaCustomizer endScreenCustomizer(ITransferService transferService,
//                                              SprukkitArenaController<SprukkitArena> arenaController) {
//        return wada -> {
//            var endScreenManager = wada.getEndScreenManager();
//            endScreenManager.onPlayMoreButton(player -> {
//                var arena = arenaController.getArenaByPlayer(player.getUniqueId());
//                assert arena != null;
//
//                var arenaInfo = arena.getData().getInfo();
//                var name = arenaInfo.getName();
//                var type = arenaInfo.getType();
//                var lobby = arena.getLobbyRealm();
//
//                var metadata = Map.of(
//                        MetadataKey.TARGET_QUEUE_NAME, name,
//                        MetadataKey.TARGET_QUEUE_TYPE, type
//                );
//                transferService.transfer(player.getUniqueId(), lobby, metadata);
//            });
//            endScreenManager.onLeaveButton(player -> {
//                var arena = arenaController.getArenaByPlayer(player.getUniqueId());
//                assert arena != null;
//                var lobby = arena.getLobbyRealm();
//                transferService.transfer(player.getUniqueId(), lobby);
//            });
//        };
//    }

}
