package dev.matswuuu.scp.wada.top;

import dev.matswuuu.config.wada.topmenu.TopDataProvider;
import dev.matswuuu.config.wada.topmenu.TopFilterProperties;
import dev.matswuuu.config.wada.topmenu.TopMenuRequest;
import dev.matswuuu.config.wada.topmenu.TopMenuSettingsProperties;
import gg.cristalix.wada.component.menu.top.data.TopData;
import gg.cristalix.wada.component.menu.top.data.player.PlayerDataTop;
import gg.cristalix.wada.component.menu.top.data.player.PlayerStatisticData;
import gg.cristalix.wada.component.menu.top.event.GlobalTopRequestEvent;
import gg.cristalix.wada.component.menu.top.event.PlayerStatsRequestEvent;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.entity.Player;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.database.FindOptions;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.database.nosql.INoSQLDatabase;
import ru.cristalix.core.permissions.IPermissionContext;
import ru.cristalix.core.permissions.IPermissionService;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RequiredArgsConstructor
public class TopMenuDataProvider implements TopDataProvider {

    private static final Pattern DB = Pattern.compile("\\$db\\((.*?)\\)");
    private static final Pattern FORMATTING_NUMBER = Pattern.compile("\\$formatting-number\\((.*?)\\)");
    private static final Pattern DATE = Pattern.compile("\\$date\\((.*?)\\)");

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    private static final long TOP_CACHE_MINUTES = 5;

    private static final long MINUTE = 60_000;
    private static final long HOUR = 60 * MINUTE;
    private static final long DAY = 24 * HOUR;
    private static final long MONTH = 30 * DAY;
    private static final long YEAR = 365 * DAY;

    private static final NavigableMap<Double, String> SUFFIXES = new TreeMap<>();

    static {
        String[] names = {"", "K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc"};
        for (int i = 1; i < names.length; i++) {
            SUFFIXES.put(Math.pow(10, 3 * i), names[i]);
        }
    }

    private final IPlayerDataService playerDataService;
    private final IPermissionService permissionService;

    private final Cache<String, CompletableFuture<Collection<IDocument>>> topDocumentsCache =
            CacheBuilder.newBuilder()
                    .expireAfterWrite(TOP_CACHE_MINUTES, TimeUnit.MINUTES)
                    .build();

    @Override
    public void loadTopData(GlobalTopRequestEvent event, TopMenuRequest request) {
        TopMenuSettingsProperties settings = request.getSettings();
        TopFilterProperties statistic = request.getStatistic();
        String path = resolvePath(statistic, request);
        if (path == null) {
            return;
        }

        String cacheKey = topCacheKey(settings.getCollectionName(), path, settings.getLimit());
        CompletableFuture<Collection<IDocument>> future;
        try {
            future = topDocumentsCache.get(cacheKey,
                    () -> findTopDocuments(settings.getCollectionName(), path, settings.getLimit()));
        } catch (ExecutionException e) {
            log.error("Failed to load top documents", e);
            return;
        }

        future.whenComplete((documents, error) -> {
            if (error != null) {
                topDocumentsCache.invalidate(cacheKey);
                log.error("Failed to load top documents", error);
                return;
            }

                    Map<UUID, IDocument> documentMap = filterDocuments(documents, settings.getHiddenPlayers());
                    permissionService.getPermissionContextList(new ArrayList<>(documentMap.keySet()))
                            .whenComplete((contexts, contextError) -> {
                                if (contextError != null) {
                                    log.error("Failed to load permission contexts", contextError);
                                    return;
                                }

                                List<PlayerDataTop> dataList = buildTopData(documentMap, contexts, statistic.getFormat(), path);
                                TopData topData = new TopData(request.getField().getDisplayName(), dataList);
                                Player player = event.getPlayer();
                                MinecraftServer.SERVER.postToMainThread(() -> request.getTopMenu().sendTopData(topData, player));
                            });
                });
    }

    @Override
    public void loadPlayerStatisticData(PlayerStatsRequestEvent event, TopMenuRequest request) {
        UUID targetId = event.getWhoRequestId();
        playerDataService.requestReadonlyData(targetId)
                .whenComplete((document, error) -> {
                    if (error != null) {
                        log.error("Failed to load player document", error);
                        return;
                    }

                    Map<String, String> data = new LinkedHashMap<>();
                    for (TopFilterProperties stat : request.getField().getStatOptions()) {
                        String path = resolvePath(stat, request);
                        Object value = document == null || path == null ? null : readValue(document, path);
                        data.put(stat.getDisplayName(), format(stat.getFormat(), value));
                    }

                    permissionService.getPermissionContext(targetId)
                            .whenComplete((context, contextError) -> {
                                if (contextError != null) {
                                    log.error("Failed to load permission context", contextError);
                                    return;
                                }

                                PlayerStatisticData playerData = PlayerStatisticData.builder()
                                        .playerId(targetId)
                                        .rawName(context.getRawUsername())
                                        .displayName(context.toDisplayName())
                                        .data(data)
                                        .build();
                                Player player = event.getPlayer();
                                MinecraftServer.SERVER.postToMainThread(() -> request.getTopMenu().sendStatsData(playerData, player));
                            });
                });
    }

    private String topCacheKey(String collectionName, String path, int limit) {
        return collectionName + "|" + path + "|" + limit;
    }

    private CompletableFuture<Collection<IDocument>> findTopDocuments(String collectionName,
                                                                      String path,
                                                                      int limit) {
        INoSQLDatabase database = playerDataService.getDatabase();
        IDocument sort = database.createDocument().put(path, -1);
        FindOptions options = FindOptions.builder()
                .limit(limit)
                .sort(sort)
                .build();
        return database.find(collectionName, database.createDocument(), options);
    }

    private Map<UUID, IDocument> filterDocuments(Collection<IDocument> documents,
                                                 Set<UUID> hiddenPlayers) {
        Map<UUID, IDocument> documentMap = new LinkedHashMap<>();
        for (IDocument document : documents) {
            UUID playerId = getPlayerId(document);
            if (playerId != null && !hiddenPlayers.contains(playerId)) {
                documentMap.put(playerId, document);
            }
        }
        return documentMap;
    }

    private List<PlayerDataTop> buildTopData(Map<UUID, IDocument> documentMap,
                                             List<IPermissionContext> contexts,
                                             String format,
                                             String path) {
        List<PlayerDataTop> dataList = new ArrayList<>(contexts.size());
        int position = 1;
        for (IPermissionContext context : contexts) {
            UUID playerId = context.getId();
            IDocument document = documentMap.get(playerId);
            if (document == null) {
                continue;
            }
            Object value = readValue(document, path);
            dataList.add(PlayerDataTop.builder()
                    .position(position++)
                    .playerId(playerId)
                    .textures(context.getTextures())
                    .displayName(context.toDisplayName())
                    .statValue(format(format, value))
                    .build());
        }
        return dataList;
    }

    private String resolvePath(TopFilterProperties filter, TopMenuRequest request) {
        String timeKey = request.getTime() == null ? null : request.getTime().getKey();
        String path = filter.getPath().get(timeKey);
        if (path == null) {
            path = filter.getPath().get("all-time");
        }
        return path;
    }

    private UUID getPlayerId(IDocument document) {
        UUID playerId = document.getUUID("_id");
        if (playerId == null) {
            playerId = document.getUUID("id");
        }
        return playerId;
    }

    private Object readValue(IDocument document, String path) {
        String[] keys = path.split("\\.");
        IDocument current = document;
        for (int i = 0; i < keys.length - 1; i++) {
            current = current.getDocument(keys[i]);
            if (current == null) {
                return null;
            }
        }
        return current.get(keys[keys.length - 1]);
    }

    private String format(String pattern, Object value) {
        String result = resolveDb(pattern, value);
        if (result.contains("$formatting-number")) {
            result = resolveFormattingNumber(result);
        } else if (result.contains("$date")) {
            result = resolveDate(result);
        }
        return result;
    }

    private String resolveDb(String pattern, Object value) {
        Matcher matcher = DB.matcher(pattern);
        StringBuilder builder = new StringBuilder();
        int lastEnd = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            builder.append(pattern, lastEnd, matcher.start());
            builder.append(value == null ? "null" : value);
            lastEnd = matcher.end();
        }
        if (!found) {
            return pattern;
        }
        return builder.append(pattern, lastEnd, pattern.length()).toString();
    }

    private String resolveFormattingNumber(String string) {
        Matcher matcher = FORMATTING_NUMBER.matcher(string);
        StringBuilder builder = new StringBuilder();
        int lastEnd = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            builder.append(string, lastEnd, matcher.start());
            builder.append(formatNumber(parseValue(matcher.group(1))));
            lastEnd = matcher.end();
        }
        if (!found) {
            return string;
        }
        return builder.append(string, lastEnd, string.length()).toString();
    }

    private String resolveDate(String string) {
        Matcher matcher = DATE.matcher(string);
        StringBuilder builder = new StringBuilder();
        int lastEnd = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            builder.append(string, lastEnd, matcher.start());
            builder.append(formatDuration((long) parseValue(matcher.group(1))));
            lastEnd = matcher.end();
        }
        if (!found) {
            return string;
        }
        return builder.append(string, lastEnd, string.length()).toString();
    }

    private double parseValue(String raw) {
        if (raw == null || raw.isEmpty() || "null".equals(raw)) {
            return 0;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatNumber(double value) {
        if (value < 1000) {
            return DECIMAL_FORMAT.format(value);
        }
        Map.Entry<Double, String> entry = SUFFIXES.floorEntry(value);
        return DECIMAL_FORMAT.format(value / entry.getKey()) + entry.getValue();
    }

    private String formatDuration(long millis) {
        if (millis < 1000) {
            return "0";
        }
        List<String> parts = new ArrayList<>();
        long remaining = millis;
        appendUnit(parts, remaining / YEAR, "y");
        remaining %= YEAR;
        appendUnit(parts, remaining / MONTH, "mo");
        remaining %= MONTH;
        appendUnit(parts, remaining / DAY, "d");
        remaining %= DAY;
        appendUnit(parts, remaining / HOUR, "h");
        remaining %= HOUR;
        appendUnit(parts, remaining / MINUTE, "m");
        if (parts.isEmpty()) {
            return "0";
        }
        return String.join(" ", parts);
    }

    private void appendUnit(List<String> parts, long value, String suffix) {
        if (value > 0) {
            parts.add(value + suffix);
        }
    }

}
