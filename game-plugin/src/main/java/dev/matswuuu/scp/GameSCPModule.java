package dev.matswuuu.scp;

import com.google.common.reflect.TypeToken;
import dev.matswuuu.config.wada.world.LocationProvider;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.arena.SCPArenaCreator;
import dev.matswuuu.scp.arena.command.ArenaTpAllCommand;
import dev.matswuuu.scp.arena.timer.TimerService;
import dev.matswuuu.scp.chat.GameChatService;
import dev.matswuuu.scp.condition.ConditionService;
import dev.matswuuu.scp.condition.RoleConditionValidator;
import dev.matswuuu.scp.config.GameConfigModule;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.handler.AuraCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.handler.ParticleCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.handler.TagCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.listener.PlayerQuitCosmeticsEventListener;
import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.item.ItemCooldownService;
import dev.matswuuu.scp.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionChoosePayload;
import dev.matswuuu.scp.item.consumable.healing.FirstAidManager;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.item.scp.SCP207ManagerImpl;
import dev.matswuuu.scp.item.scp.SCP268ManagerImpl;
import dev.matswuuu.scp.item.scp.SCP428VManagerImpl;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.item.tyingdevice.TyingDeviceService;
import dev.matswuuu.scp.lifecycle.LifecycleManager;
import dev.matswuuu.scp.listener.cancellable.CancellableEventListener;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.command.MapCommand;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.elevator.listener.PlayerSelectElevatorFloorPayloadListener;
import dev.matswuuu.scp.map.item.MapItemMenu;
import dev.matswuuu.scp.map.item.MapItemService;
import dev.matswuuu.scp.map.item.container.ContainerService;
import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.map.permission.ObjectPermissionService;
import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.listener.SCP914SetModePayloadListener;
import dev.matswuuu.scp.map.scp914.listener.SCP914StartPayloadListener;
import dev.matswuuu.scp.map.scp914.listener.SCP914RecipeMenuOpenListener;
import dev.matswuuu.scp.map.sterilization.SterilizationService;
import dev.matswuuu.scp.map.tunnel.TunnelService;
import dev.matswuuu.scp.map.warhead.WarheadService;
import dev.matswuuu.scp.match.GameMatchService;
import dev.matswuuu.scp.player.AnimationService;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.player.StaminaService;
import dev.matswuuu.scp.player.command.ScaleCommand;
import dev.matswuuu.scp.player.command.WalkSpeedCommand;
import dev.matswuuu.scp.player.listener.PlayerJoinArenaDataEventListener;
import dev.matswuuu.scp.player.listener.GameModLoadedEventListener;
import dev.matswuuu.scp.player.listener.SpectateListener;
import dev.matswuuu.scp.player.listener.StatisticsListener;
import dev.matswuuu.scp.player.listener.item.PlayerItemEventListener;
import dev.matswuuu.scp.player.rejoin.RejoinService;
import dev.matswuuu.scp.player.rejoin.DisconnectNpcService;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.PointRoleSpawnLocationProvider;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.role.scp.scp049.SCP049Manager;
import dev.matswuuu.scp.role.scp.scp096.SCP096Manager;
import dev.matswuuu.scp.role.scp.scp106.SCP106Manager;
import dev.matswuuu.scp.role.scp.scp173.SCP173Manager;
import dev.matswuuu.scp.role.scp.scp343.SCP343Manager;
import dev.matswuuu.scp.role.scp.scp939.SCP939Manager;
import dev.matswuuu.scp.role.scp.scp035.SCP035Manager;
import dev.matswuuu.scp.util.MetadataKey;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.voice.VoiceChatService;
import dev.matswuuu.scp.wada.EndScreenCustomizer;
import dev.matswuuu.wada.WadaAddons;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.karma.IKarmaService;
import ru.cristalix.core.karma.KarmaService;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.core.transfer.ITransferService;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

public class GameSCPModule extends SCPModule<GameConfigModule> {

    private IArenaController<IArena> arenaController;
    private ConditionService conditionService;
    private ItemCooldownService itemCooldownService;
    private GameMatchService matchService;
    private CorpseService corpseService;
    private FirstAidManager firstAidManager;
    private MapItemService mapItemService;
    private RebornService rebornService;
    private GameService gameService;
    private LifecycleManager lifecycleManager;
    private GameChatService gameChatService;

    private MapItemMenu mapItemMenu;
    private CamouflageManager camouflageManager;
    private CosmeticsService cosmeticsService;
    private RejoinService rejoinService;
    private DisconnectNpcService disconnectNpcService;

    private DoorService doorService;
    private ElevatorService elevatorService;
    private TimerService timerService;
    private SCP914Manager scp914Manager;
    private SCP939Manager scp939Manager;
    private SCP343Manager scp343Manager;
    private SCP096Manager scp096Manager;
    private SCP173Manager scp173Manager;
    private SCP049Manager scp049Manager;
    private SCP106Manager scp106Manager;
    private SCP035Manager scp035Manager;
    private SCP207ManagerImpl scp207Manager;
    private SCP428VManagerImpl scp428VManager;
    private AnimationService animationService;
    private ContainerService containerService;
    private ItemHolderService itemHolderService;
    private TunnelService tunnelService;
    private TyingDeviceService tyingDeviceService;
    private WarheadService warheadService;
    private SterilizationService sterilizationService;
    private ItemLimitService itemLimitService;
    private VoiceChatService voiceChatService;

    public GameSCPModule(Plugin plugin,
                         ObjectMapper objectMapper,
                         GameConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected void registerControllers() {
        this.arenaController = IMultiArenaService.get().getArenaController();
        this.gameChatService = new GameChatService(arenaController, configModule.getChatConfig());
        this.itemLimitService = new ItemLimitService(configModule.getItemLimitConfig());
    }

    @Override
    protected void registerBeans() {
        arenaController.setCreateHandler("SCP_NEW", new SCPArenaCreator(plugin, (GameSCPMapService) mapService, configModule.getMapConfig()));

        IKarmaService karmaService = new KarmaService(ISocketClient.get());
        CoreApi.get().registerService(IKarmaService.class, karmaService);

        LocationProvider locationProvider = _ -> Bukkit.getWorld(GameSCPArena.DEFAULT_WORLD).getSpawnLocation();
        configModule.getWadaConfigModule().init(locationProvider, Wada.get());
        configModule.getWadaAddonsConfigModule().init(WadaAddons.get());

        this.conditionService = new ConditionService();
        conditionService.registerValidator(new RoleConditionValidator());
        this.itemCooldownService = new ItemCooldownService();
        this.matchService = new GameMatchService(
                IRealmService.get(),
                ISocketClient.get(),
                arenaController,
                "null"
        );
        this.gameService = new GameService(
                (GameRoleService) roleService,
                (GameSessionPlayerService) playerService,
                messageService,
                matchService,
                configModule.getGameConfig(),
                IDisplayService.get()
        );

        this.mapItemMenu = new MapItemMenu(itemService, conditionService, messageService, arenaController);

        this.camouflageManager = new CamouflageManager(
                (GameRoleService) roleService,
                playerService,
                itemCooldownService,
                messageService
        );
        messageService.registerListener(SCPChannel.CAMOUFLAGE_SELECTION_CHOOSE,
                CamouflageSelectionChoosePayload.class,
                camouflageManager::onCamouflageSelectionChoose);

        this.rejoinService = new RejoinService(ISocketClient.get(), configModule.getRejoinConfig());
        this.disconnectNpcService = new DisconnectNpcService(
                plugin,
                rejoinService,
                gameService,
                (GameRoleService) roleService,
                configModule.getRejoinConfig(),
                IDisplayService.get()
        );

        this.cosmeticsService = new CosmeticsService(configModule.getCosmeticsConfig());
        var particleService = new CosmeticsParticleService(cosmeticsService, messageService);
        cosmeticsService.registerHandler(CosmeticsType.AURA, new AuraCosmeticsHandler());
        cosmeticsService.registerHandler(CosmeticsType.PARTICLE, new ParticleCosmeticsHandler(particleService));
        cosmeticsService.registerHandler(CosmeticsType.TAG, new TagCosmeticsHandler(ITabService.get(), IChatService.get()));

        this.corpseService = new CorpseService(IPermissionService.get(), gameService);
        this.firstAidManager = new FirstAidManager(corpseService);
        this.mapItemService = new MapItemService(itemService, conditionService);
        this.rebornService = new RebornService(
                arenaController,
                gameService,
                (GameRoleService) roleService,
                corpseService,
                configModule.getRebornConfig(),
                mapItemService
        );
        this.lifecycleManager = new LifecycleManager(gameService);
        gameService.setLifecycleManager(lifecycleManager);

        var scpMapService = (GameSCPMapService) mapService;
        scpMapService.setGameService(gameService);
        scpMapService.setRebornService(rebornService);
        scpMapService.setLifecycleManager(lifecycleManager);

        this.doorService = new DoorService(scpMapService, messageService, new ObjectPermissionService(), configModule.getMapConfig());
        this.elevatorService = new ElevatorService(scpMapService, doorService, messageService);
        this.timerService = new TimerService(gameService, configModule.getTimerConfig());
        this.scp207Manager = new SCP207ManagerImpl(damageService);
        this.scp428VManager = new SCP428VManagerImpl(itemCooldownService);
        this.scp914Manager = new SCP914Manager(itemService, messageService, configModule.getMapConfig(), itemLimitService);
        this.scp939Manager = new SCP939Manager(plugin, gameChatService, configModule.getScp939Config());
        this.scp343Manager = new SCP343Manager(configModule.getScp343Config());
        this.scp096Manager = new SCP096Manager(configModule.getScp096Config());
        this.scp173Manager = new SCP173Manager(damageService, configModule.getScp173Config());
        this.scp049Manager = new SCP049Manager(corpseService, (GameRoleService) roleService, rebornService, scp207Manager, configModule.getScp049Config());
        this.scp106Manager = new SCP106Manager(damageService, plugin, doorService, configModule.getScp106Config());
        this.scp035Manager = new SCP035Manager(damageService, configModule.getScp035Config());

        this.animationService = new AnimationService();
        this.containerService = new ContainerService((GameSCPMapService) mapService, itemService, new ObjectPermissionService(), itemLimitService);
        this.itemHolderService = new ItemHolderService(itemService, messageService, configModule.getMapConfig(), itemLimitService);
        this.tyingDeviceService = new TyingDeviceService((GameSessionPlayerService) playerService, rebornService);
        this.warheadService = new WarheadService(damageService, doorService, configModule.getMapConfig(), elevatorService);
        this.sterilizationService = new SterilizationService(configModule.getGameConfig(), doorService, damageService, elevatorService);
        this.tunnelService = new TunnelService((GameRoleService) roleService, (GameSessionPlayerService) playerService, scp207Manager, rebornService, configModule.getMapConfig(), gameService, tyingDeviceService);

        this.voiceChatService = new VoiceChatService(plugin, configModule.getChatConfig(), arenaController);
        voiceChatService.init();

        new EndScreenCustomizer(arenaController, ITransferService.get()).init(Wada.get());

        ((GameRoleService) roleService).registerLocationProvider(scp035Manager);
        ((GameRoleService) roleService).registerLocationProvider(new PointRoleSpawnLocationProvider());

        gameService.addKeyBinding(
                KeyBinding.builder()
                        .defaultKey(35) // H
                        .category("SCP")
                        .description(SCPi18n.SCP_GAME_BIND_ITEM_MENU)
                        .onPlayerPressed((player, _) -> mapItemMenu.open(player.getBungeePlayer()))
                        .build()
        );
        gameService.addKeyBinding(
                KeyBinding.builder()
                        .defaultKey(0x16) // U
                        .category("SCP")
                        .description("Механики")
                        .onPlayerPressed((player, _) -> WadaAddons.get().getMenuManager().getTutorialMenu().openArchive(player))
                        .build()
        );
    }

    @Override
    protected void registerCommands(IBukkitCommanderService commanderService) {
        super.registerCommands(commanderService);
        commanderService.registerCommand(new MapCommand(mapService, arenaController));
        commanderService.registerCommand(new ArenaTpAllCommand(arenaController));
        commanderService.registerCommand(new WalkSpeedCommand());
        commanderService.registerCommand(new ScaleCommand());
    }

    @Override
    protected void registerEventListeners(PluginManager pluginManager) {
        super.registerEventListeners(pluginManager);

        pluginManager.registerEvents(lifecycleManager, plugin);

        lifecycleManager.registerLifecycle(gameService);
        lifecycleManager.registerLifecycle(disconnectNpcService);
        lifecycleManager.registerLifecycle((GameSCPMapService) mapService);
        lifecycleManager.registerLifecycle(new CancellableEventListener());
        lifecycleManager.registerLifecycle(new PlayerItemEventListener(itemLimitService));
        lifecycleManager.registerLifecycle(new SpectateListener(gameService));
        lifecycleManager.registerLifecycle(new StatisticsListener());
        lifecycleManager.registerLifecycle(new StaminaService());
        lifecycleManager.registerLifecycle(doorService);
        lifecycleManager.registerLifecycle(elevatorService);
        lifecycleManager.registerLifecycle(corpseService);
        lifecycleManager.registerLifecycle(firstAidManager);
        lifecycleManager.registerLifecycle(rebornService);
        lifecycleManager.registerLifecycle(timerService);
        lifecycleManager.registerLifecycle(scp914Manager);
        lifecycleManager.registerLifecycle(scp939Manager);
        lifecycleManager.registerLifecycle(scp343Manager);
        lifecycleManager.registerLifecycle(scp096Manager);
        lifecycleManager.registerLifecycle(scp173Manager);
        lifecycleManager.registerLifecycle(scp049Manager);
        lifecycleManager.registerLifecycle(scp106Manager);
        lifecycleManager.registerLifecycle(scp035Manager);
        lifecycleManager.registerLifecycle(scp207Manager);
        lifecycleManager.registerLifecycle(scp428VManager);
        lifecycleManager.registerLifecycle(gameChatService);
        lifecycleManager.registerLifecycle(mapItemService);
        lifecycleManager.registerLifecycle((GameRoleService) roleService);
        lifecycleManager.registerLifecycle(animationService);
        lifecycleManager.registerLifecycle(containerService);
        lifecycleManager.registerLifecycle(itemHolderService);
        lifecycleManager.registerLifecycle(tunnelService);
        lifecycleManager.registerLifecycle(tyingDeviceService);
        lifecycleManager.registerLifecycle(warheadService);
        lifecycleManager.registerLifecycle(sterilizationService);
        lifecycleManager.registerLifecycle(camouflageManager);
        lifecycleManager.registerLifecycle(voiceChatService);

        var joinDataEventListener = new PlayerJoinArenaDataEventListener(
                gameService,
                roleService,
                cosmeticsService,
                rejoinService,
                IPermissionService.get()
        );
        pluginManager.registerEvents(joinDataEventListener, plugin);

        pluginManager.registerEvents(new PlayerQuitCosmeticsEventListener(cosmeticsService), plugin);

        var modLoadedEventListener = new GameModLoadedEventListener(
                arenaController,
                doorService,
                elevatorService,
                itemHolderService,
                scp914Manager
        );
        lifecycleManager.registerLifecycle(modLoadedEventListener);
        pluginManager.registerEvents(modLoadedEventListener, plugin);
    }

    @Override
    protected void registerMessageListeners(MessageService messageService) {
        super.registerMessageListeners(messageService);
        messageService.registerListener(new PlayerSelectElevatorFloorPayloadListener(elevatorService));
        messageService.registerListener(new SCP914StartPayloadListener(scp914Manager));
        messageService.registerListener(new SCP914SetModePayloadListener(scp914Manager));
        messageService.registerListener(new SCP914RecipeMenuOpenListener(scp914Manager, itemService, messageService));
    }

    @Override
    protected SessionPlayerService getPlayerService() {
        return new GameSessionPlayerService(arenaController, ITabService.get());
    }

    @Override
    protected RoleService getRoleService() {
        return new GameRoleService(
                configModule.getRoleConfig(),
                itemService,
                gameChatService,
                IDisplayService.get(),
                itemLimitService,
                IPermissionService.get()
        );
    }

    @Override
    protected SCP207Manager getSCP207Manager() {
        return scp207Manager;
    }

    @Override
    protected SCP268Manager getSCP268Manager() {
        return new SCP268ManagerImpl(itemCooldownService);
    }

    @Override
    protected SCP428VManager getSCP428VManager() {
        return scp428VManager;
    }

    @Override
    protected SCPMapService getMapService() {
        return new GameSCPMapService(
                plugin,
                objectMapper,
                IMapService.get(),
                arenaController,
                ISocketClient.get()
        );
    }

}
