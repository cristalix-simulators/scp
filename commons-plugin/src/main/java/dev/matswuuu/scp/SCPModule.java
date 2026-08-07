package dev.matswuuu.scp;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.MessageServiceImpl;
import dev.matswuuu.message.queue.DeferredMessageHandler;
import dev.matswuuu.message.queue.QueueInfo;
import dev.matswuuu.scp.config.ConfigModule;
import dev.matswuuu.scp.config.command.ReloadConfigCommand;
import dev.matswuuu.scp.core.realm.RealmInitializer;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.permission.PermissionListener;
import dev.matswuuu.scp.permission.PermissionService;
import dev.matswuuu.scp.item.command.ItemCommand;
import dev.matswuuu.scp.item.command.ItemGiveCommand;
import dev.matswuuu.scp.item.command.ItemListCommand;
import dev.matswuuu.scp.item.command.ItemMenuCommand;
import dev.matswuuu.scp.item.command.nbt.GetAllNbtListCommand;
import dev.matswuuu.scp.item.command.nbt.GetNbtTagsCommand;
import dev.matswuuu.scp.item.command.nbt.NbtCommand;
import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.item.menu.listener.ItemSelectPayloadListener;
import dev.matswuuu.scp.item.provider.card.CardItemNbtProvider;
import dev.matswuuu.scp.item.provider.camouflage.CamouflageItemNbtProvider;
import dev.matswuuu.scp.item.provider.consumable.healing.HealingItemNbtProvider;
import dev.matswuuu.scp.item.provider.scp.SCP207ItemNbtProvider;
import dev.matswuuu.scp.item.provider.scp.SCP268ItemNbtProvider;
import dev.matswuuu.scp.item.provider.scp.SCP428VItemNbtProvider;
import dev.matswuuu.scp.item.provider.tyingdevice.TyingDeviceNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.bullet.BulletItemNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.gun.GunNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.gun.MGFR0NbtProvider;
import dev.matswuuu.scp.item.provider.weapon.gun.MicroHidNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.gun.ShotgunNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.grenade.FlashGrenadeNbtProvider;
import dev.matswuuu.scp.item.provider.weapon.grenade.FragGrenadeNbtProvider;
import dev.matswuuu.scp.item.listener.ItemOwnerListener;
import dev.matswuuu.scp.item.listener.consumable.ConsumableListener;
import dev.matswuuu.scp.item.listener.scp.SCPItemListener;
import dev.matswuuu.scp.item.listener.weapon.grenade.GrenadeListener;
import dev.matswuuu.scp.item.listener.weapon.gun.GunListener;
import dev.matswuuu.scp.item.listener.weapon.gun.PlayerRechargeGunPayloadListener;
import dev.matswuuu.scp.item.listener.weapon.gun.microhid.MicroHIDListener;
import dev.matswuuu.scp.item.listener.weapon.gun.microhid.PlayerStopMicroHIDPayloadListener;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.item.service.consumable.HealingItemService;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.item.service.weapon.grenade.GrenadeService;
import dev.matswuuu.scp.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.item.service.weapon.gun.MicroHIDManager;
import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.player.listener.GetPvpVersionEventListener;
import dev.matswuuu.scp.player.listener.SlotFocusedEventListener;
import dev.matswuuu.scp.resourcepack.ResourcePackService;
import dev.matswuuu.scp.role.RoleService;
import gg.cristalix.wada.Wada;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.MapService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.core.tab.ITabService;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public abstract class SCPModule<T extends ConfigModule> implements AppModule {

    protected final Plugin plugin;
    protected final ScheduledExecutorService executor;
    protected final ObjectMapper objectMapper;
    protected final T configModule;

    protected MessageService messageService;
    protected PermissionService permissionService;
    protected ResourcePackService resourcePackService;
    protected SCPMapService mapService;
    protected RoleService roleService;
    protected ItemService itemService;
    protected ItemSelectMenu itemSelectMenu;
    protected SessionPlayerService playerService;
    protected DamageService damageService;
    protected HealingItemService healingItemService;
    protected GrenadeService grenadeService;
    protected GunService gunService;
    protected MicroHIDManager microHIDManager;

    public SCPModule(Plugin plugin,
                     ObjectMapper objectMapper,
                     T configModule) {
        this.plugin = plugin;
        this.executor = Executors.newScheduledThreadPool(0, Thread.ofVirtual().factory());
        this.objectMapper = objectMapper;
        this.configModule = configModule;
    }

    protected abstract void registerBeans();

    protected abstract void registerControllers();

    protected abstract SessionPlayerService getPlayerService();

    protected abstract RoleService getRoleService();

    protected abstract SCP207Manager getSCP207Manager();

    protected abstract SCP268Manager getSCP268Manager();

    protected abstract SCP428VManager getSCP428VManager();

    protected abstract SCPMapService getMapService();

    protected void registerEventListeners(PluginManager pluginManager) {
        pluginManager.registerEvents(new PermissionListener(permissionService), plugin);

        pluginManager.registerEvents(new GetPvpVersionEventListener(), plugin);
        pluginManager.registerEvents(new SlotFocusedEventListener(playerService), plugin);

        pluginManager.registerEvents(new ItemOwnerListener(), plugin);
        pluginManager.registerEvents(new ConsumableListener(playerService, healingItemService), plugin);
        pluginManager.registerEvents(new SCPItemListener(playerService, getSCP207Manager(), getSCP268Manager(), getSCP428VManager()), plugin);
        pluginManager.registerEvents(new GrenadeListener(playerService, grenadeService, damageService, Wada.get()), plugin);
        pluginManager.registerEvents(new GunListener(playerService, gunService), plugin);
        pluginManager.registerEvents(new MicroHIDListener(playerService, microHIDManager), plugin);

        DeferredMessageHandler messageHandler = new DeferredMessageHandler(plugin, "scp:mod-loaded");
        messageHandler.addQueueInfo(new QueueInfo("scp", Set.of("scp-mod"), QueueInfo.Action.PASS));
        pluginManager.registerEvents(messageHandler, plugin);
    }

    protected void registerMessageListeners(MessageService messageService) {
        messageService.registerListener(new PlayerRechargeGunPayloadListener(playerService, gunService));
        messageService.registerListener(new PlayerStopMicroHIDPayloadListener(microHIDManager));
        messageService.registerListener(new ItemSelectPayloadListener(itemService, itemSelectMenu));
    }

    protected void registerItemServices() {
        itemService = new ItemService(configModule.getItemConfig());
        itemService.registerProvider(new FlashGrenadeNbtProvider());
        itemService.registerProvider(new FragGrenadeNbtProvider());
        itemService.registerProvider(new GunNbtProvider());
        itemService.registerProvider(new MGFR0NbtProvider());
        itemService.registerProvider(new ShotgunNbtProvider());
        itemService.registerProvider(new MicroHidNbtProvider());
        itemService.registerProvider(new BulletItemNbtProvider());
        itemService.registerProvider(new TyingDeviceNbtProvider());
        itemService.registerProvider(new CardItemNbtProvider());
        itemService.registerProvider(new CamouflageItemNbtProvider());
        itemService.registerProvider(new HealingItemNbtProvider());
        itemService.registerProvider(new SCP428VItemNbtProvider());
        itemService.registerProvider(new SCP268ItemNbtProvider());
        itemService.registerProvider(new SCP207ItemNbtProvider());

        this.itemSelectMenu = new ItemSelectMenu(itemService, messageService);

        this.damageService = new DamageService(playerService);

        this.gunService = new GunService(playerService, plugin, damageService);
        this.grenadeService = new GrenadeService(playerService, Wada.get());
        this.healingItemService = new HealingItemService(playerService);
        this.microHIDManager = new MicroHIDManager(playerService, gunService);

        Bukkit.getScheduler().runTaskTimer(plugin, healingItemService::activate, 0, 20);
        Bukkit.getScheduler().runTaskTimer(plugin, grenadeService::explode, 0, 2);
        Bukkit.getScheduler().runTaskTimer(plugin, gunService::tick, 0, 2);
        Bukkit.getScheduler().runTaskTimer(plugin, microHIDManager::shoot, 0, 2);
    }

    protected void registerCommands(IBukkitCommanderService commanderService) {
        commanderService.registerCommand(new ReloadConfigCommand(configModule.getConfigService()));
        commanderService.registerCommand(new NbtCommand(new GetNbtTagsCommand(), new GetAllNbtListCommand()));
        commanderService.registerCommand(new ItemCommand(
                new ItemGiveCommand(itemService),
                new ItemMenuCommand(itemSelectMenu),
                new ItemListCommand(itemService)
        ));
    }

    @Override
    public void init() {
        CoreApi coreApi = CoreApi.get();

        IMapService mapService = new MapService();
        coreApi.registerService(IMapService.class, mapService);

        IRealmService realmService = coreApi.getService(IRealmService.class);
        IPermissionService permissionService = coreApi.getService(IPermissionService.class);
        ITabService tabService = coreApi.getService(ITabService.class);
        IBukkitCommanderService commanderService = coreApi.getService(IBukkitCommanderService.class);

        this.messageService = new MessageServiceImpl(plugin, objectMapper);

        this.resourcePackService = new ResourcePackService(configModule.getResourcePackConfig());
        this.permissionService = new PermissionService(configModule.getPermissionConfig());
        registerControllers();
        this.mapService = getMapService();
        this.playerService = getPlayerService();

        registerItemServices();
        this.roleService = getRoleService();
        registerBeans();

        Bukkit.getScheduler().runTaskTimer(plugin, this.mapService::unloadIdleTmpMaps, 0, 12000);

        new RealmInitializer(realmService, configModule.getRealmConfig());

//        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
//        donateMenu.setBalanceProvider(new SimulatorBalanceProvider(invoiceService));
//        donateMenu.setDonateCustomizer(new SimulatorDonateCustomizer(donateService));
//
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        registerEventListeners(pluginManager);
        registerMessageListeners(messageService);
        registerCommands(commanderService);

        realmService.getCurrentRealmInfo().setStatus(RealmStatus.WAITING_FOR_PLAYERS);
    }

    @Override
    public void destroy() {
        executor.shutdownNow();
    }

}
