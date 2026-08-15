package dev.matswuuu.scp;

import dev.matswuuu.config.bukkit.itemstack.ItemStackProperties;
import dev.matswuuu.config.wada.topmenu.TopMenuCustomizer;
import dev.matswuuu.config.wada.world.LocationProvider;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.admin.AdminService;
import dev.matswuuu.scp.config.LobbyConfigModule;
import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.database.MongoModule;
import dev.matswuuu.scp.donate.DonateService;
import dev.matswuuu.scp.donate.PlayerDonateEventListener;
import dev.matswuuu.scp.donate.SCPBalanceProvider;
import dev.matswuuu.scp.donate.SCPDonateCustomizer;
import dev.matswuuu.scp.donate.command.OpenDonateMenuCommand;
import dev.matswuuu.scp.donate.processor.CoinDonateProcessor;
import dev.matswuuu.scp.donate.processor.CosmeticsDonateProcessor;
import dev.matswuuu.scp.donate.processor.RoleDonateProcessor;
import dev.matswuuu.scp.listener.cancellable.CancellableEventListener;
import dev.matswuuu.scp.leaderboard.LeaderboardService;
import dev.matswuuu.scp.leaderboard.command.LeaderboardCommand;
import dev.matswuuu.scp.leaderboard.listener.PlayerJoinLeaderboardEventListener;
import dev.matswuuu.scp.map.command.MapCommand;
import dev.matswuuu.scp.menu.MenuService;
import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.rejoin.PlayerCanRejoinEventListener;
import dev.matswuuu.scp.player.rejoin.command.ReconnectCommand;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.handler.AuraCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.listener.BuyCosmeticsPayloadListener;
import dev.matswuuu.scp.cosmetics.listener.EquipCosmeticsPayloadListener;
import dev.matswuuu.scp.cosmetics.listener.LoadCosmeticsCategoryRequestPayloadListener;
import dev.matswuuu.scp.cosmetics.listener.RemoveCosmeticsPayloadListener;
import dev.matswuuu.scp.cosmetics.lootbox.CosmeticsLootBoxMenu;
import dev.matswuuu.scp.cosmetics.lootbox.LootBoxService;
import dev.matswuuu.scp.cosmetics.lootbox.RequestLoadRewardsPayloadListener;
import dev.matswuuu.scp.cosmetics.lootbox.UnboxLootBoxPayloadListener;
import dev.matswuuu.scp.cosmetics.handler.ParticleCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.handler.TagCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.listener.PlayerQuitCosmeticsEventListener;
import dev.matswuuu.scp.cosmetics.listener.PlayerJoinQueueCosmeticsEventListener;
import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.listener.LobbyItemEventListener;
import dev.matswuuu.scp.player.SCPPlayerFactory;
import dev.matswuuu.scp.player.SCPPlayerInitializer;
import dev.matswuuu.scp.player.command.coins.CoinsCommand;
import dev.matswuuu.scp.player.command.xp.XpCommand;
import dev.matswuuu.scp.player.listener.ModLoadedEventListener;
import dev.matswuuu.scp.player.listener.PlayerDataLoadEventListener;
import dev.matswuuu.scp.player.listener.PlayerJoinEventListener;
import dev.matswuuu.scp.queue.listener.QueueEventListener;
import dev.matswuuu.scp.role.LobbyRoleService;
import dev.matswuuu.scp.role.command.RoleCommand;
import dev.matswuuu.scp.role.listener.PlayerFlexibleNpcInteractRoleInventoryEventListener;
import dev.matswuuu.scp.target.InventoryService;
import dev.matswuuu.scp.target.TargetEntityService;
import dev.matswuuu.scp.target.listener.TargetEventListener;
import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.SpeedZoneService;
import dev.matswuuu.scp.match.MatchService;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.queue.QueueServiceImpl;
import dev.matswuuu.scp.queue.ban.QueueBanService;
import dev.matswuuu.scp.queue.ban.QueueBanServiceImpl;
import dev.matswuuu.scp.queue.banner.QueueBannerServiceImpl;
import dev.matswuuu.scp.queue.command.QueueCommand;
import dev.matswuuu.scp.queue.hud.QueueHudService;
import dev.matswuuu.scp.queue.hud.QueueHudServiceImpl;
import dev.matswuuu.scp.reward.WinRewardService;
import dev.matswuuu.scp.tutorial.PlayerFlexibleNpcInteractTutorialMenuEventListener;
import dev.matswuuu.scp.wada.top.PlayerFlexibleNpcInteractTopMenuEventListener;
import dev.matswuuu.scp.wada.top.TopMenuDataProvider;
import dev.matswuuu.scp.season.PendingStatistics;
import dev.matswuuu.scp.season.SeasonService;
import dev.matswuuu.multiarena.ArenaService;
import dev.matswuuu.multiarena.configuration.LobbyConfig;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.world.BaseWorld;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.banner.data.Banner;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.coupons.CouponsService;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.lobby.ILobbyService;
import ru.cristalix.core.lobby.LobbyService;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.multiarena.MultiArenaService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.party.BukkitPartyService;
import ru.cristalix.core.party.IPartyService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import ru.cristalix.core.statistic.MongoPlayerStatisticService;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.core.transfer.ITransferService;
import ru.cristalix.core.transfer.TransferService;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class LobbySCPModule extends SCPModule<LobbyConfigModule> {

    private LeaderboardService leaderboardService;
    private DonateService donateService;
    private IInvoiceService invoiceService;
    private ICouponsService couponsService;
    private ArenaService arenaService;
    private QueueBannerServiceImpl queueBannerService;
    private QueueHudService queueHudService;
    private QueueBanService queueBanService;
    private QueueServiceImpl queueService;
    private CosmeticsService cosmeticsService;
    private CosmeticsParticleService particleService;
    private CosmeticsLootBoxMenu lootBoxMenu;
    private LootBoxService lootBoxService;
    private InventoryService inventoryService;
    private TargetEntityService targetEntityService;
    private AdminService adminService;
    private TopMenuCustomizer topMenuCustomizer;

    private SCPPlayerFactory playerFactory;
    private SCPPlayerInitializer playerInitializer;

    private SeasonService seasonService;
    private PendingStatistics pendingStatistics;

    private CosmeticsMenu cosmeticsMenu;

    private MenuService menuService;

    private LobbyItemEventListener lobbyItemEventListener;

    private PlayerCanRejoinEventListener playerCanRejoinEventListener;

    private final MongoModule mongoModule;

    public LobbySCPModule(Plugin plugin,
                          ObjectMapper objectMapper,
                          LobbyConfigModule configModule,
                          MongoModule mongoModule) {
        super(plugin, objectMapper, configModule);
        this.mongoModule = mongoModule;
    }

    @Override
    protected void registerControllers() {
        CoreApi coreApi = CoreApi.get();
        ISocketClient socketClient = coreApi.getSocketClient();

        this.invoiceService = new InvoiceService(socketClient);
        coreApi.registerService(IInvoiceService.class, invoiceService);
        this.couponsService = new CouponsService(socketClient);
        coreApi.registerService(ICouponsService.class, couponsService);

        IPlayerDataService playerDataService = coreApi.getService(IPlayerDataService.class);
        IPlayerStatisticService statisticService = new MongoPlayerStatisticService(playerDataService);
        CoreApi.get().registerService(IPlayerStatisticService.class, statisticService);

        this.donateService = new DonateService(invoiceService, couponsService, configModule.getDonateConfig());
    }

    @Override
    protected void registerBeans() {
        CoreApi coreApi = CoreApi.get();
        ISocketClient socketClient = coreApi.getSocketClient();

        BaseWorld map = BaseWorld.loadLatest(IMapService.get(), "SCP", "lobby").join();

        LocationProvider locationProvider = worldObjectProperties ->
                map.requirePoint(worldObjectProperties.getLocation()).getAdjustedLocation();
        configModule.getWadaConfigModule().init(locationProvider, Wada.get());
        configModule.getWadaAddonsConfigModule().init(WadaAddons.get());

        IRealmService realmService = coreApi.getService(IRealmService.class);
        IPermissionService permissionService = coreApi.getService(IPermissionService.class);
        ITabService tabService = CoreApi.get().getService(ITabService.class);
        IChatService chatService = CoreApi.get().getService(IChatService.class);
        IPlayerDataService playerDataService = coreApi.getService(IPlayerDataService.class);

        this.topMenuCustomizer = configModule.getWadaConfigModule().getTopMenuCustomizer();
        topMenuCustomizer.setDataProvider(new TopMenuDataProvider(playerDataService, permissionService));

        IPartyService partyService = new BukkitPartyService(socketClient);
        coreApi.registerService(IPartyService.class, partyService);
        ITransferService transferService = new TransferService(socketClient);
        coreApi.registerService(ITransferService.class, transferService);
        IMultiArenaService multiArenaService = new MultiArenaService(socketClient);
        coreApi.registerService(IMultiArenaService.class, multiArenaService);
        LobbyService lobbyService = new LobbyService();
        coreApi.registerService(ILobbyService.class, lobbyService);
        IPlayerStatisticService statisticService = coreApi.getService(IPlayerStatisticService.class);

        this.leaderboardService = new LeaderboardService(permissionService, statisticService, configModule.getLeaderboardConfig());
        executor.scheduleAtFixedRate(() -> leaderboardService.updateLeaderboards(false), 0, 1, TimeUnit.MINUTES);

        this.seasonService = new SeasonService(configModule.getSeasonConfig(), statisticService);
        this.pendingStatistics = new PendingStatistics(playerDataService, statisticService);
        WinRewardService winRewardService = new WinRewardService(
                configModule.getWinRewardConfig(),
                (LobbyPlayerService) playerService,
                playerDataService
        );
        new MatchService(socketClient, mongoModule, objectMapper, pendingStatistics, winRewardService, playerDataService);

        Bukkit.getScheduler().runTaskTimer(plugin, ((LobbyPlayerService) playerService)::incrementPlaytime, 0, 60 * 20);

        this.arenaService = new ArenaService(socketClient, realmService, multiArenaService, configModule.getArenaConfig());

        this.queueBanService = new QueueBanServiceImpl();
        this.queueHudService = new QueueHudServiceImpl(arenaService, configModule.getLobbyConfig());
        this.queueService = new QueueServiceImpl(
                queueBanService,
                partyService,
                queueHudService,
                socketClient,
                configModule.getArenaConfig()
        );
        Bukkit.getScheduler().runTaskTimer(plugin, queueService::updateTotalOnline, 0, 60 * 20);

        this.queueBannerService = new QueueBannerServiceImpl(map, queueService, multiArenaService, configModule.getLobbyConfig());
        Bukkit.getScheduler().runTaskTimer(plugin, queueBannerService::update, 0, 20);

        this.cosmeticsService = new CosmeticsService(configModule.getCosmeticsConfig());
        this.particleService = new CosmeticsParticleService(cosmeticsService, messageService);
        cosmeticsService.registerHandler(CosmeticsType.AURA, new AuraCosmeticsHandler());
        cosmeticsService.registerHandler(CosmeticsType.PARTICLE, new ParticleCosmeticsHandler(particleService));
        cosmeticsService.registerHandler(CosmeticsType.TAG, new TagCosmeticsHandler(tabService, chatService));

        this.inventoryService = new InventoryService();
        this.targetEntityService = new TargetEntityService(map, configModule.getTargetEntityConfig());
        this.adminService = new AdminService((LobbyRoleService) roleService, permissionService, messageService);

        SpeedZoneService speedZoneService = new SpeedZoneService(map, configModule.getLobbyConfig());
        Bukkit.getScheduler().runTaskTimer(plugin, speedZoneService::tick, 0, 10);

        this.playerFactory = new SCPPlayerFactory();
        this.playerInitializer = new SCPPlayerInitializer(
                resourcePackService,
                (LobbyPlayerService) playerService,
                cosmeticsService
        );

        this.cosmeticsMenu = new CosmeticsMenu(cosmeticsService, messageService);
        this.menuService = new MenuService(messageService);

        this.lootBoxMenu = new CosmeticsLootBoxMenu(
                messageService,
                cosmeticsService,
                configModule.getCosmeticsConfig(),
                (LobbyPlayerService) playerService,
                menuService
        );
        lootBoxMenu.init();
        this.lootBoxService = new LootBoxService(map, lootBoxMenu, configModule.getCosmeticsConfig());

        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        donateMenu.setBalanceProvider(new SCPBalanceProvider(invoiceService));
        donateMenu.setDonateCustomizer(new SCPDonateCustomizer(donateService));

        donateService.registerProcessor(new RoleDonateProcessor(roleService));
        donateService.registerProcessor(new CoinDonateProcessor((LobbyPlayerService) playerService));
        donateService.registerProcessor(new CosmeticsDonateProcessor(cosmeticsService, cosmeticsMenu));

        Wada.get().getProfileManager().setEnabled(true);

        LobbyConfig lobbyConfig = configModule.getLobbyConfig().get();
        Map<Integer, ItemStackProperties> items = lobbyConfig.getItems();

        lobbyService.setAutoFlyCondition(player -> player.hasPermission("lobby.fly"));

        this.lobbyItemEventListener = new LobbyItemEventListener();
        lobbyItemEventListener.registerItem(0, items.get(0).getItemStack(), _ -> true, _ -> {});
        lobbyItemEventListener.registerItem(
                3,
                items.get(3).getItemStack(),
                player -> player.hasPermission("scp.test-panel"),
                player -> adminService.openPanel(player)
        );
        lobbyItemEventListener.registerItem(
                6,
                items.get(6).getItemStack(),
                _ -> true,
                player -> cosmeticsMenu.open(player.getBungeePlayer())
        );
        lobbyItemEventListener.registerItem(
                7,
                items.get(7).getItemStack(),
                _ -> true,
                donateMenu::open
        );
        lobbyItemEventListener.registerItem(
                8,
                items.get(8).getItemStack(),
                _ -> true,
                player -> transferService.transfer(player.getUniqueId(), RealmId.of("HUB"))
        );

        lobbyService.addSpawnLocation(map.requirePoint("spawn").getAdjustedLocation());
        lobbyService.enableSpigotSpawnLocationEvent();
    }

    @Override
    protected SessionPlayerService getPlayerService() {
        return new LobbyPlayerService(
                CoreApi.get().getService(IPlayerStatisticService.class),
                configModule.getWinRewardConfig()
        );
    }

    @Override
    protected RoleService getRoleService() {
        return new LobbyRoleService(configModule.getRoleConfig(), donateService);
    }

    @Override
    protected SCP207Manager getSCP207Manager() {
        return new SCP207Manager() {
            @Override
            public void addEffect(SCPPlayer scpPlayer, ItemStack itemStack) {

            }

            @Override
            public void removeEffect(SCPPlayer scpPlayer) {

            }
        };
    }

    @Override
    protected SCP268Manager getSCP268Manager() {
        return (_, _) -> {};
    }

    @Override
    protected SCP428VManager getSCP428VManager() {
        return (_, _) -> {};
    }

    @Override
    protected SCPMapService getMapService() {
        return new SCPMapService(objectMapper, IMapService.get());
    }

    @Override
    protected void registerEventListeners(PluginManager pluginManager) {
        super.registerEventListeners(pluginManager);
        var coreApi = CoreApi.get();
        playerCanRejoinEventListener = new PlayerCanRejoinEventListener(coreApi.getSocketClient(), coreApi.getService(ITransferService.class));
        pluginManager.registerEvents(new ModLoadedEventListener(playerInitializer), plugin);
        pluginManager.registerEvents(new PlayerDataLoadEventListener(playerFactory, playerInitializer, objectMapper), plugin);
        pluginManager.registerEvents(new PlayerJoinEventListener(playerInitializer), plugin);
        pluginManager.registerEvents(new PlayerQuitCosmeticsEventListener(cosmeticsService), plugin);
        pluginManager.registerEvents(new QueueEventListener(queueService, (LobbyRoleService) roleService), plugin);
        pluginManager.registerEvents(new CancellableEventListener(), plugin);
        pluginManager.registerEvents(lobbyItemEventListener, plugin);
        pluginManager.registerEvents(new PlayerFlexibleNpcInteractRoleInventoryEventListener(roleService, itemService, messageService), plugin);
        pluginManager.registerEvents(new PlayerFlexibleNpcInteractTopMenuEventListener(topMenuCustomizer), plugin);
        pluginManager.registerEvents(new PlayerDonateEventListener(donateService), plugin);
        pluginManager.registerEvents(new TargetEventListener(inventoryService, targetEntityService, itemSelectMenu), plugin);
        pluginManager.registerEvents(new PlayerJoinQueueCosmeticsEventListener(), plugin);
        pluginManager.registerEvents(new PlayerJoinLeaderboardEventListener(leaderboardService), plugin);
        pluginManager.registerEvents(new PlayerFlexibleNpcInteractTutorialMenuEventListener(), plugin);
    }

    @Override
    protected void registerMessageListeners(MessageService messageService) {
        super.registerMessageListeners(messageService);
        messageService.registerListener(new RemoveCosmeticsPayloadListener(cosmeticsService, cosmeticsMenu));
        messageService.registerListener(new EquipCosmeticsPayloadListener(cosmeticsService, cosmeticsMenu));
        messageService.registerListener(new BuyCosmeticsPayloadListener(
                cosmeticsService,
                cosmeticsMenu,
                (LobbyPlayerService) playerService,
                menuService
        ));
        messageService.registerListener(new LoadCosmeticsCategoryRequestPayloadListener(cosmeticsService, messageService));
        messageService.registerListener(new UnboxLootBoxPayloadListener(lootBoxService, lootBoxMenu));
        messageService.registerListener(new RequestLoadRewardsPayloadListener(lootBoxService, lootBoxMenu));
    }

    @Override
    protected void registerCommands(IBukkitCommanderService commanderService) {
        super.registerCommands(commanderService);
        commanderService.registerCommand(new CoinsCommand((LobbyPlayerService) playerService));
        commanderService.registerCommand(new XpCommand((LobbyPlayerService) playerService));
        commanderService.registerCommand(new QueueCommand(queueService, configModule.getArenaConfig()));
        commanderService.registerCommand(new RoleCommand((LobbyRoleService) roleService, configModule.getRoleConfig()));
        commanderService.registerCommand(new OpenDonateMenuCommand());
        commanderService.registerCommand(new MapCommand());
        commanderService.registerCommand(new LeaderboardCommand(leaderboardService));
        commanderService.registerCommand(new ReconnectCommand(playerCanRejoinEventListener));
    }

}
