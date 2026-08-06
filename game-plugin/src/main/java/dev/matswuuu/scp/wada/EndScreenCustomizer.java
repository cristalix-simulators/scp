package dev.matswuuu.scp.wada;

import dev.matswuuu.config.wada.WadaConfigModule;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.util.MetadataKey;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.endscreen.IEndScreenManager;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;

public class EndScreenCustomizer {

    private final IArenaController<IArena> arenaController;
    private final ITransferService transferService;

    public EndScreenCustomizer(IArenaController<IArena> arenaController,
                               ITransferService transferService) {
        this.arenaController = arenaController;
        this.transferService = transferService;
    }

    public void init(Wada wada) {
        IEndScreenManager endScreenManager = wada.getEndScreenManager();
        endScreenManager.onPlayMoreButton(player -> {
            var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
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
            var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
            assert arena != null;
            var lobby = arena.getLobbyRealm();
            transferService.transfer(player.getUniqueId(), lobby);
        });
    }

}
