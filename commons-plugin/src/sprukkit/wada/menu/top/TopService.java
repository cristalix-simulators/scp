package dev.matswuuu.sprukkit.wada.menu.top;

import dev.matswuuu.sprukkit.pattern.FormattingService;
import dev.matswuuu.sprukkit.statistic.LeaderboardEntry;
import dev.matswuuu.sprukkit.wada.menu.top.configuration.TopFieldProperties;
import dev.matswuuu.sprukkit.wada.menu.top.configuration.TopFilterProperties;
import dev.matswuuu.sprukkit.wada.menu.top.configuration.TopMenuConfiguration;
import dev.matswuuu.sprukkit.wada.menu.top.configuration.TopSettingsProperties;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.menu.top.data.TopData;
import gg.cristalix.wada.component.menu.top.data.player.PlayerDataTop;
import gg.cristalix.wada.component.menu.top.data.player.PlayerStatisticData;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TopService {

    FormattingService formattingService;
    IPermissionService permissionService;
    TopMenuConfiguration topConfiguration;
    Wada wada;

    @PostConstruct
    public void init() {
        var settings = getSettings();
        if (settings != null) {
            var topMenu = wada.getMenuManager().getTopMenu();
            topMenu.setSettings(settings.toTopSetting());
        }
    }

    public TopSettingsProperties getSettings() {
        return topConfiguration.getSettings();
    }

    public void open(Player... players) {
        var settings = getSettings();
        var topMenu = wada.getMenuManager().getTopMenu();
        topMenu.sendSettings(settings.toTopSetting(), players);
        topMenu.open(players);
    }

    public void loadTop(TopFilterProperties fieldProperties,
                        Flux<LeaderboardEntry> entries,
                        Player... players) {
        entries.collectList().subscribe(entriesList -> {
            var documentMap = new LinkedHashMap<UUID, Document>();
            for (var entry : entriesList) {
                var document = new Document();
                document.put("value", entry.getTotal());
                documentMap.put(entry.getUniqueId(), document);
            }
            var ids = new ArrayList<>(documentMap.sequencedKeySet());

            permissionService.getPermissionContextList(ids).thenAccept(contexts -> {
                var dataList = new ArrayList<PlayerDataTop>(contexts.size());
                var position = 1;
                for (var context : contexts) {
                    var playerId = context.getId();
                    var variables = Map.of(
                            "document", documentMap.get(playerId),
                            "permissionContext", context
                    );
                    var formatted = formattingService.format(fieldProperties.getFormat(), variables);
                    var playerData = PlayerDataTop.builder()
                            .position(position++)
                            .playerId(playerId)
                            .textures(context.getTextures())
                            .displayName(context.toDisplayName())
                            .statValue(formatted)
                            .build();
                    dataList.add(playerData);
                }

                var topData = new TopData(fieldProperties.getDisplayName(), dataList);
                wada.getMenuManager().getTopMenu().sendTopData(topData, players);
            }).exceptionally(e -> {
                log.error("Error during loading top", e);
                return null;
            });
        });
    }

    public void loadPlayerData(TopFieldProperties field,
                               Player player,
                               UUID playerId,
                               Flux<LeaderboardEntry> entries) {
        entries.collectList().subscribe(entriesList -> {
            permissionService.getPermissionContext(playerId).thenAccept(context -> {
                var statistics = field.getStatOptions();
                var stats = new LinkedHashMap<String, String>();
                for (var i = 0; i < statistics.size(); i++) {
                    var statistic = statistics.get(i);
                    var entry = entriesList.get(i);

                    var document = new Document();
                    document.put("value", entry == null ? 0 : entry.getTotal());
                    var variables = Map.<String, Object>of("document", document);
                    var formatted = formattingService.format(statistic.getFormat(), variables);

                    stats.put(statistic.getDisplayName(), formatted);
                }

                var playerData = new PlayerStatisticData(
                        context.getId(),
                        context.getRawUsername(),
                        context.toDisplayName(),
                        stats
                );

                wada.getMenuManager().getTopMenu().sendStatsData(playerData, player);
            }).exceptionally(e -> {
                log.error("Error during loading player data", e);
                return null;
            });
        });
    }

}
