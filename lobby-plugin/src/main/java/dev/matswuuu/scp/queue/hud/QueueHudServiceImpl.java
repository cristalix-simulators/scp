package dev.matswuuu.scp.queue.hud;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.multiarena.data.queue.QueueData;
import dev.matswuuu.scp.util.PlayerUtil;
import dev.matswuuu.sprukkit.multiarena.ArenaService;
import dev.matswuuu.sprukkit.multiarena.configuration.LobbyConfig;
import dev.matswuuu.scp.queue.hud.config.QueueHudProperties;
import gg.cristalix.wada.component.queue.data.Queue;
import gg.cristalix.wada.util.WadaUtil;
import gg.cristalix.wada.Wada;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public class QueueHudServiceImpl implements QueueHudService {

    private final ArenaService arenaService;
    private final ConfigSupplier<LobbyConfig> lobbyConfig;

    public QueueHudServiceImpl(ArenaService arenaService,
                               ConfigSupplier<LobbyConfig> lobbyConfig) {
        this.arenaService = arenaService;
        this.lobbyConfig = lobbyConfig;
    }

    private Map<String, Object> getVariables(QueueData queueData) {
        var players = queueData.getPlayers();
        var queueProperties = queueData.getQueueProperties();
        var init = queueProperties.initPlayers();
        var max = queueProperties.maxPlayers();
        return Map.of(
                QueueHudService.WAITING, players.size(),
                QueueHudService.INIT, init,
                QueueHudService.MAX, max,
                QueueHudService.LEFT, init - players.size()
        );
    }

    private QueueHudProperties getProperties(QueueData queueData) {
        var arenaProperties = arenaService.getArenaData(queueData);
        var name = arenaProperties.getName();
        var type = arenaProperties.getType();
        return lobbyConfig.get().getHud().getOrDefault(name, Map.of()).get(type);
    }

    @Override
    public void sendHud(QueueData queueData) {
        var bannerProperties = getProperties(queueData);
        if (bannerProperties == null) return;

        var variables = getVariables(queueData);
        var title = bannerProperties.getTitle();
        var description = bannerProperties.getDescription().i18n(variables);
        var image = bannerProperties.getImage();
        var mode = bannerProperties.getMode();
        var color =  bannerProperties.getColor();
        var type = bannerProperties.getType();
        var players = PlayerUtil.getPlayers(queueData.getPlayers());

        var queue = Queue.builder()
                .title(title)
                .description(description)
                .mode(mode)
                .image(image)
                .url(image.startsWith("http"))
                .banner(type == QueueHudProperties.Type.BANNER)
                .color(color)
                .build();
        Wada.get().getQueueManager().show(queue, players);
    }

    @Override
    public void removeHud(Collection<UUID> ids) {
        var players = WadaUtil.UUIDToPlayersCollection(ids);
        Wada.get().getQueueManager().remove(players);
    }

}
