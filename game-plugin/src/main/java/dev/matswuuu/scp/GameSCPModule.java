package dev.matswuuu.scp;

import com.google.common.reflect.TypeToken;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.arena.SCPArenaCreator;
import dev.matswuuu.scp.arena.command.ArenaTpAllCommand;
import dev.matswuuu.scp.condition.ConditionService;
import dev.matswuuu.scp.condition.RoleConditionValidator;
import dev.matswuuu.scp.config.GameConfigModule;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.handler.AuraCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.handler.ParticleCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.handler.TagCosmeticsHandler;
import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.item.ItemCooldownService;
import dev.matswuuu.scp.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionChoosePayload;
import dev.matswuuu.scp.item.scp.SCP207ManagerImpl;
import dev.matswuuu.scp.item.scp.SCP268ManagerImpl;
import dev.matswuuu.scp.item.scp.SCP428VManagerImpl;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.listener.cancellable.CancellableEventListener;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.command.MapCommand;
import dev.matswuuu.scp.map.item.MapItemMenu;
import dev.matswuuu.scp.map.item.MapItemService;
import dev.matswuuu.scp.match.GameMatchService;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.player.command.ScaleCommand;
import dev.matswuuu.scp.player.command.WalkSpeedCommand;
import dev.matswuuu.scp.player.listener.PlayerJoinArenaDataEventListener;
import dev.matswuuu.scp.player.listener.SpectateListener;
import dev.matswuuu.scp.player.listener.StatisticsListener;
import dev.matswuuu.scp.player.listener.item.PlayerItemEventListener;
import dev.matswuuu.scp.player.rejoin.RejoinService;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.util.MetadataKey;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.tab.ITabService;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

public class GameSCPModule extends SCPModule<GameConfigModule> {

    private IArenaController<IArena> arenaController;
    private ConditionService conditionService;
    private ItemCooldownService itemCooldownService;
    private GameMatchService matchService;
    private CorpseService corpseService;
    private MapItemService mapItemService;
    private RebornService rebornService;
    private GameService gameService;

    private MapItemMenu mapItemMenu;
    private CamouflageManager camouflageManager;
    private CosmeticsService cosmeticsService;
    private RejoinService rejoinService;

    public GameSCPModule(Plugin plugin,
                         ObjectMapper objectMapper,
                         GameConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected void registerBeans() {
        IMultiArenaService multiArenaService = IMultiArenaService.get();
        this.arenaController = multiArenaService.getArenaController();
        arenaController.setCreateHandler("SCP_NEW", new SCPArenaCreator(plugin, (GameSCPMapService) mapService, configModule.getMapConfig()));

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
                configModule.getMapConfig(),
                IDisplayService.get()
        );

        this.mapItemMenu = new MapItemMenu(itemService, conditionService, messageService, arenaController);

        this.camouflageManager = new CamouflageManager(
                (GameRoleService) roleService,
                playerService,
                itemCooldownService,
                messageService,
                plugin
        );
        messageService.registerListener(SCPChannel.CAMOUFLAGE_SELECTION_CHOOSE,
                CamouflageSelectionChoosePayload.class,
                camouflageManager::onCamouflageSelectionChoose);

        this.rejoinService = new RejoinService(ISocketClient.get(), configModule.getMapConfig());

        this.cosmeticsService = new CosmeticsService(configModule.getCosmeticsConfig());
        var particleService = new CosmeticsParticleService(cosmeticsService, messageService);
        cosmeticsService.registerHandler(CosmeticsType.AURA, new AuraCosmeticsHandler());
        cosmeticsService.registerHandler(CosmeticsType.PARTICLE, new ParticleCosmeticsHandler(particleService));
        cosmeticsService.registerHandler(CosmeticsType.TAG, new TagCosmeticsHandler(
                CoreApi.get().getService(ITabService.class),
                CoreApi.get().getService(IChatService.class)
        ));

        this.corpseService = new CorpseService(plugin, IPermissionService.get());
        this.mapItemService = new MapItemService(itemService, conditionService);
        this.rebornService = new RebornService(
                arenaController,
                gameService,
                (GameRoleService) roleService,
                corpseService,
                configModule.getRebornConfig().get(),
                mapItemService
        );

        gameService.addKeyBinding(
                KeyBinding.builder()
                        .defaultKey(35) // H
                        .category("SCP")
                        .description(SCPi18n.SCP_GAME_BIND_ITEM_MENU)
                        .onPlayerPressed((player, _) -> mapItemMenu.open(player.getBungeePlayer()))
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
        pluginManager.registerEvents(new CancellableEventListener(), plugin);
        pluginManager.registerEvents(new PlayerItemEventListener(), plugin);
        pluginManager.registerEvents(new SpectateListener(gameService), plugin);
        pluginManager.registerEvents(new StatisticsListener(), plugin);
        pluginManager.registerEvents(new PlayerJoinArenaDataEventListener(
                roleService,
                cosmeticsService,
                rejoinService,
                IPermissionService.get()
        ), plugin);
    }

    @Override
    protected SessionPlayerService getPlayerService() {
        return null;
    }

    @Override
    protected RoleService getRoleService() {
        return null;
    }

    @Override
    protected SCP207Manager getSCP207Manager() {
        return new SCP207ManagerImpl(damageService);
    }

    @Override
    protected SCP268Manager getSCP268Manager() {
        return new SCP268ManagerImpl(itemCooldownService, plugin);
    }

    @Override
    protected SCP428VManager getSCP428VManager() {
        return new SCP428VManagerImpl(itemCooldownService);
    }

    @Override
    protected SCPMapService getMapService() {
        return new GameSCPMapService(
                objectMapper,
                IMapService.get(),

        );
    }

}
