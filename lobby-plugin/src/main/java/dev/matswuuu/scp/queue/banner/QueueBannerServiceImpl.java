package dev.matswuuu.scp.queue.banner;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.sprukkit.multiarena.configuration.LobbyConfig;
import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.banner.config.QueueBannerProperties;
import dev.matswuuu.world.BaseWorld;
import dev.matswuuu.world.WorldPoint;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import org.jetbrains.annotations.NotNull;
import ru.cristalix.core.multiarena.IMultiArenaService;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class QueueBannerServiceImpl implements QueueBannerService {

    private final Map<QueueBannerProperties, WorldText> bannerMap = new HashMap<>();
    private final BaseWorld map;
    private final QueueService queueService;
    private final IMultiArenaService multiArenaService;

    public QueueBannerServiceImpl(BaseWorld map,
                                  QueueService queueService,
                                  IMultiArenaService multiArenaService,
                                  ConfigSupplier<LobbyConfig> lobbyConfig) {
        this.map = map;
        this.queueService = queueService;
        this.multiArenaService = multiArenaService;
        init(lobbyConfig.get());
    }

    public void init(LobbyConfig lobbyConfig) {
        for (var banner : lobbyConfig.getBanners()) {
            createBanner(banner);
        }
    }

    private CompletableFuture<Map<String, Object>> getVariables(QueueBannerProperties bannerProperties) {
        var arenaType = bannerProperties.getArenaType();
        var arenaName = bannerProperties.getArenaName();
        return multiArenaService.getOnlineOnArenas(arenaType, arenaName).thenApply(online -> {
            var queueOnline = queueService.getQueueList(arenaType, arenaName).stream()
                    .mapToInt(queueData -> queueData.getPlayers().size())
                    .sum();
            return Map.of(
                    QueueBannerService.PLAYING, online,
                    QueueBannerService.WAITING, queueOnline
            );
        });
    }

    public void update() {
        var worldTextManager = Wada.get().getWorldTextManager();
        for (var e : bannerMap.entrySet()) {
            var properties = e.getKey();
            var worldText = e.getValue();

            getVariables(properties).thenAccept(variables -> {
                var i18n = properties.getText().i18n(variables);
                if (!worldText.getText().equals(i18n)) {
                    worldTextManager.setText(worldText, i18n);
                }
            });
        }
    }

    @Override
    public void createBanner(@NotNull QueueBannerProperties bannerProperties) {
        WorldPoint point = map.requirePoint(bannerProperties.getLocation());
        var worldText = WorldText.builder()
                .location(point.getAdjustedLocation())
                .backgroundColor(Palette.BLACK_62)
                .lookAtPlayerX(false)
                .lookAtPlayerY(false)
                .scale(2.5)
                .build();
        Wada.get().getWorldTextManager().add(worldText);
        bannerMap.put(bannerProperties, worldText);
    }

}
