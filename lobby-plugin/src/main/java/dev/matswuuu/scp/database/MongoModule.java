package dev.matswuuu.scp.database;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.AppModule;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.player.persistence.SCPPlayerDocument;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;
import ru.cristalix.core.database.nosql.mongo.MongoDatabase;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

public class MongoModule implements AppModule {

    private static final String STRING = "mongodb://%s:%s@%s/%s?replicaSet=cri0";

    private final Plugin plugin;
    private final ObjectMapper objectMapper;
    private final ConfigSupplier<MongoConfig> mongoConfig;

    private MongoDatabase c7xDatabase;

    public MongoModule(Plugin plugin,
                       ObjectMapper objectMapper,
                       ConfigSupplier<MongoConfig> mongoConfig) {
        this.plugin = plugin;
        this.objectMapper = objectMapper;
        this.mongoConfig = mongoConfig;
    }

    private String serialize(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) {
            return null;
        }

        SCPGamePlayer scpPlayer = player.getBungeePlayer();
        SCPPlayerDocument document = scpPlayer.toDocument();
        return objectMapper.writerFor(document.getClass()).writeValueAsString(document);
    }

    public MongoDatabase getC7xDatabase() {
        return c7xDatabase;
    }

    public String getMatchCollection() {
        return mongoConfig.get().getMatchCollection();
    }

    public com.mongodb.reactivestreams.client.MongoDatabase getDatabase() {
        return getC7xDatabase().getDatabase();
    }

    @Override
    public void init() {
        String user = mongoConfig.get().getUser();
        String password = mongoConfig.get().getPassword();
        String databaseName = mongoConfig.get().getDatabase();
        String hosts = String.join(",", mongoConfig.get().getHosts());
        String connectionString = String.format(STRING, user, password, hosts, databaseName);

        this.c7xDatabase = new MongoDatabase();
        c7xDatabase.connect(connectionString).join();

        String playerCollection = mongoConfig.get().getPlayerCollection();
        PlayerDataService playerDataService = new PlayerDataService(c7xDatabase, playerCollection);
        playerDataService.setCacheUpdateHandler(playerId -> {
            String json = serialize(playerId);
            return json == null ? null : c7xDatabase.createDocument().fromJson(json);
        });
        CoreApi.get().registerService(IPlayerDataService.class, playerDataService);

        PlayerChangeConnectionStateListener stateListener = new PlayerChangeConnectionStateListener(playerDataService);
        Bukkit.getPluginManager().registerEvents(stateListener, plugin);
    }

}
