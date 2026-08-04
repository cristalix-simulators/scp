package dev.matswuuu.sprukkit;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.authlib.properties.PropertyMap;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.account.AccountService;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.chat.BukkitChatService;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.command.BukkitCommandService;
import ru.cristalix.core.command.ICommandService;
import ru.cristalix.core.commander.BukkitCommanderService;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.display.BukkitDisplayService;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.event.AccountEvent;
import ru.cristalix.core.formatting.Formatting;
import ru.cristalix.core.internal.BukkitInternals;
import ru.cristalix.core.internal.FastBukkitInternals;
import ru.cristalix.core.internal.WEInjector;
import ru.cristalix.core.listener.join.DefaultJoinListener;
import ru.cristalix.core.metric.BukkitMetricService;
import ru.cristalix.core.metric.IMetricService;
import ru.cristalix.core.mod.IModDeliveryService;
import ru.cristalix.core.mod.ImplModDeliveryService;
import ru.cristalix.core.mod.provider.FolderModsProvider;
import ru.cristalix.core.mojang.CoreAuthService;
import ru.cristalix.core.multiarena.ArenaController;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.multiarena.MultiArenaService;
import ru.cristalix.core.nbt.FastNbtSupport;
import ru.cristalix.core.nbt.NbtSupport;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.network.PacketNameHelper;
import ru.cristalix.core.network.SocketClient;
import ru.cristalix.core.oldcommand.IOldCommandService;
import ru.cristalix.core.oldcommand.OldBukkitOldCommandService;
import ru.cristalix.core.p13n.IBukkitP13nService;
import ru.cristalix.core.permissions.BukkitPermissionService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.ping.BukkitPingService;
import ru.cristalix.core.realm.BukkitRealmService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.sign.EditSignListener;
import ru.cristalix.core.spectate.ISpectateService;
import ru.cristalix.core.spectate.SpectateService;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.core.tab.TabService;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;
import ru.cristalix.core.transfer.ITransferService;
import ru.cristalix.core.transfer.TransferService;
import ru.cristalix.core.util.PaperCheck;

import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CoreInitializer<T extends Plugin & Listener> {

    public void initialize(T plugin) {
        ProtocolInjector.getInstance().inject(plugin);
        Server server = plugin.getServer();
        Logger logger = plugin.getLogger();
        BukkitPlatform platform = new BukkitPlatform(server, logger, plugin);
        platform.setProperty("threadpool.size", Integer.parseInt((String)System.getenv().getOrDefault("CORE_POOL_SIZE", "2"), 10));
        CoreApi api = CoreApi.get();
        api.init(platform);
        EventBus<Class<?>> bus = api.bus();
        JavaTaskScheduler.setScheduler(new ThreadPoolJavaTaskScheduler(api.getThreadPool()));

        BukkitInternals internals;
        try {
            BukkitInternals.setInstance(internals = new FastBukkitInternals());
            NbtSupport.setInstance(new FastNbtSupport());
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Unable to start", ex);
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        Backups.install(() -> server.dispatchCommand(server.getConsoleSender(), "save-all flush")).ifPresent((t) -> logger.log(Level.SEVERE, "Failed to install posix signal (USR1) for backups!", t));
        GlobalSerializers.configure((builder) -> builder.registerTypeAdapter(PropertyMap.class, new PropertyMap.Serializer()));
        ISocketClient socketClient = new SocketClient(logger);
        api.setSocketClient(socketClient);
        socketClient.setAutoReconnect(true);
        boolean enableMinifyMode = Boolean.parseBoolean((String)System.getenv().getOrDefault("CORE_USE_MINIFYMODE", "false"));
        AccountService accountService = new AccountService(socketClient);
        api.registerService(IAccountService.class, accountService);
        BukkitDisplayService displayService = new BukkitDisplayService();
        api.registerService(IDisplayService.class, displayService);
        Objects.requireNonNull(internals);
        BukkitRealmService realmService = new BukkitRealmService(bus, socketClient, internals::setMaxPlayers, displayService);
        api.registerService(IRealmService.class, realmService);
        BukkitPermissionService permissionService = new BukkitPermissionService(socketClient);
        api.registerService(IPermissionService.class, permissionService);
        if (!enableMinifyMode) {
            BukkitChatService chatService = new BukkitChatService(permissionService, plugin.getServer());
            api.registerService(IChatService.class, chatService);
            TabService tabService = new TabService(platform, permissionService);
            api.registerService(ITabService.class, tabService);
        }

        BukkitCommandService commandService = new BukkitCommandService(socketClient);
        api.registerService(ICommandService.class, commandService);
        boolean enableOldCommandService = Boolean.parseBoolean((String)System.getenv().getOrDefault("CORE_USE_OLDCOMMANDSERVICE", "false"));
        if (enableOldCommandService) {
            OldBukkitOldCommandService oldCommandService = new OldBukkitOldCommandService(socketClient);
            api.registerService(IOldCommandService.class, oldCommandService);
        }

        BukkitCommanderService commanderService = new BukkitCommanderService(plugin, logger);
        api.registerService(IBukkitCommanderService.class, commanderService);
        if (System.getenv("CORE_MOD_DELIVERY") != null) {
            IModDeliveryService modDeliveryService = new ImplModDeliveryService(plugin);
            modDeliveryService.registerProvider(new FolderModsProvider(Paths.get("./mods")));
            api.registerService(IModDeliveryService.class, modDeliveryService);
        }

        IBukkitP13nService.register(plugin, socketClient, internals);
        api.registerService(IMetricService.class, new BukkitMetricService());
        boolean multiArenaServer = Boolean.parseBoolean((String)System.getenv().getOrDefault("MULTIARENA_SERVER", "false"));
        if (multiArenaServer) {
            MultiArenaService multiArenaService = new MultiArenaService(socketClient);
            TransferService transferService = new TransferService(socketClient);
            api.registerService(ITransferService.class, transferService);
            multiArenaService.setArenaController(new ArenaController(plugin, socketClient, realmService, transferService, bus));
            api.registerService(IMultiArenaService.class, multiArenaService);
        }

        SpectateService spectateService = new SpectateService(plugin, permissionService, commanderService);
        api.registerService(ISpectateService.class, spectateService);

        try {
            new CoreAuthService();
        } catch (Throwable e) {
            e.printStackTrace();
        }

        if (!api.isOffline()) {
            PacketNameHelper.defaultInit();
            String towerIp = (String)System.getenv().getOrDefault("TOWER_IP", "tower.c7x.dev");
            String textPort = (String)Objects.requireNonNull(System.getenv("TOWER_PORT"), "TOWER_PORT");
            int towerPort = Integer.parseInt(textPort, 10);
            socketClient.connect(towerIp, towerPort, CoreCredentials.fromEnvironment());
            socketClient.waitForHandshake();
        }

        BukkitPlatformEventExecutor eventExecutor = platform.getPlatformEventExecutor();
        Cache<UUID, Set<String>> errorMap = CacheBuilder.newBuilder().expireAfterWrite(7L, TimeUnit.SECONDS).concurrencyLevel(2).build();
        new BukkitPingService(plugin, internals);
        Bukkit.getPluginManager().registerEvents(new DefaultJoinListener(permissionService, internals, bus, errorMap), plugin);
        Bukkit.getPluginManager().registerEvents(new EditSignListener(), plugin);
        eventExecutor.registerListener(PlayerQuitEvent.class, plugin, (exx) -> {
            Player p = exx.getPlayer();
            UUID uuid = p.getUniqueId();
            bus.post(new AccountEvent.Unload(uuid, p.getName()));
        }, EventPriority.HIGH, false);
        eventExecutor.registerListener(PlayerJoinEvent.class, plugin, (exx) -> {
            Player p = exx.getPlayer();
            if (p.isOnline()) {
                UUID uuid = p.getUniqueId();
                internals.injectPlayer(p);
                Set<String> errors = (Set)errorMap.getIfPresent(uuid);
                if (errors != null) {
                    errorMap.invalidate(uuid);
                    p.sendMessage(Formatting.error("Во время захода на сервер произошли ошибки: "));
                    errors.forEach((s) -> p.sendMessage(Formatting.error(s)));
                }
            }

        }, EventPriority.HIGHEST, false);
        internals.postToMainThreadNextTick(() -> {
            if (!PaperCheck.isDiamondPaper()) {
                List<String> toRemove = Arrays.asList("plugins", "pl", "version", "ver", "v", "rl", "reload");
                ArrayList<String> clone = new ArrayList(toRemove.size() * 3);
                clone.addAll(toRemove);
                clone.addAll((Collection)toRemove.stream().map("bukkit:"::concat).collect(Collectors.toList()));
                clone.addAll((Collection)toRemove.stream().map("minecraft:"::concat).collect(Collectors.toList()));
                Set var10001 = internals.getKnownCommands().keySet();
                Objects.requireNonNull(var10001);
                clone.forEach(var10001::remove);
            }

            WEInjector.inject(logger).ifPresent((t) -> logger.log(Level.WARNING, "Injection into WorldEdit has failed"));
        });
    }

    public void stop() {
        CoreApi.get().stop();
    }

}
