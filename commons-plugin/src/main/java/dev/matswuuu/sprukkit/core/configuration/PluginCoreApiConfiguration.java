package dev.matswuuu.sprukkit.core.configuration;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import ru.cristalix.core.account.AccountService;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.chat.BukkitChatService;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.command.BukkitCommandService;
import ru.cristalix.core.command.ICommandService;
import ru.cristalix.core.commander.BukkitCommanderService;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.coupons.BukkitCouponsService;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.display.BukkitDisplayService;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.internal.BukkitInternals;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.MapService;
import ru.cristalix.core.metric.BukkitMetricService;
import ru.cristalix.core.metric.IMetricService;
import ru.cristalix.core.mod.IModDeliveryService;
import ru.cristalix.core.mod.ImplModDeliveryService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.openstat.IOpenStatService;
import ru.cristalix.core.openstat.OpenStatService;
import ru.cristalix.core.p13n.IBukkitP13nService;
import ru.cristalix.core.p13n.IP13nService;
import ru.cristalix.core.permissions.BukkitPermissionService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.ping.BukkitPingService;
import ru.cristalix.core.realm.BukkitRealmService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.core.tab.TabService;

@ConfigurationProperties("sprukkit.core")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PluginCoreApiConfiguration {

    int corePoolSize = 2;

    @ConditionalOnMissingBean
    @Bean
    public JavaTaskScheduler coreTaskScheduler(ThreadPoolTaskScheduler taskScheduler) {
        var scheduler = new JavaTaskScheduler() {

            @Override
            public void invoke(Runnable command) {
                taskScheduler.execute(command);
            }

        };
//        JavaTaskScheduler.setScheduler(scheduler);
        return scheduler;
    }

    @ConditionalOnMissingBean
    @Bean
    public IPlatform platform(AbstractSpringPlugin plugin) {
//        var platform = new BukkitPlatform(plugin.getServer(), 3plugin.getLogger(), plugin);
//        platform.setProperty("threadpool.size", corePoolSize);
//        return platform;
        return CoreApi.get().getPlatform();
    }

    @ConditionalOnMissingBean
    @Bean(destroyMethod = "stop")
    public CoreApi coreApi(IPlatform platform, ISocketClient socketClient) {
        var api = CoreApi.get();
//        api.init(platform);
//        api.setSocketClient(socketClient);
        return api;
    }

    @ConditionalOnMissingBean
    @Bean
    public BukkitInternals bukkitInternals() {
//        var internals = new FastBukkitInternals();
//        BukkitInternals.setInstance(internals);
//        NbtSupport.setInstance(new FastNbtSupport());
//        return internals;
        return BukkitInternals.internals();
    }

    @ConditionalOnMissingBean
    @Bean
    public IModDeliveryService modDeliveryService(AbstractSpringPlugin plugin) {
        return new ImplModDeliveryService(plugin);
    }

    @ConditionalOnMissingBean
    @Bean
    public IPermissionService permissionService(ISocketClient socketClient) {
        return new BukkitPermissionService(socketClient);
    }

    @ConditionalOnMissingBean
    @Lazy
    @Bean
    public IRealmService realmService(EventBus<?> eventBus,
                                      ISocketClient socketClient,
                                      BukkitInternals internals,
                                      IDisplayService displayService) {
        return new BukkitRealmService(
                eventBus,
                socketClient,
                internals::setMaxPlayers,
                displayService
        );
    }

    @ConditionalOnMissingBean
    @Bean
    public IAccountService accountService(ISocketClient socketClient) {
        return new AccountService(socketClient);
    }

    @ConditionalOnMissingBean
    @Bean
    public IDisplayService displayService() {
        return new BukkitDisplayService();
    }

    @ConditionalOnMissingBean
    @Bean
    public IChatService chatService(IPermissionService permissionService,
                                    AbstractSpringPlugin plugin) {
        return new BukkitChatService(permissionService, plugin.getServer());
    }

    @DependsOn("bukkitInternals")
    @ConditionalOnMissingBean
    @Bean
    public ITabService tabService(IPlatform platform,
                                  IPermissionService permissionService) {
        return new TabService((IServerPlatform) platform, permissionService);
    }

    @ConditionalOnMissingBean
    @Bean
    public ICommandService commandService(ISocketClient socketClient) {
        return new BukkitCommandService(socketClient);
    }

    @ConditionalOnMissingBean
    @Bean
    public IBukkitCommanderService commanderService(AbstractSpringPlugin plugin) {
        return new BukkitCommanderService(plugin, plugin.getLogger());
    }

    @Bean
    public IP13nService p13nService() {
        return IBukkitP13nService.get();
    }

    @ConditionalOnMissingBean
    @Bean
    public IMetricService metricService() {
        return new BukkitMetricService();
    }

    @ConditionalOnMissingBean
    @Bean
    public IMapService mapService() {
        return new MapService();
    }

    @ConditionalOnMissingBean
    @Lazy
    @Bean
    public ICouponsService couponService(ISocketClient socketClient,
                                         ICommandService commandService) {
        return new BukkitCouponsService(socketClient, commandService);
    }

    @ConditionalOnMissingBean
    @Bean
    public BukkitPingService pingService(AbstractSpringPlugin plugin,
                                         BukkitInternals bukkitInternals) {
        return new BukkitPingService(plugin, bukkitInternals);
    }

    @ConditionalOnMissingBean
    @Bean
    public IOpenStatService openStatService(ISocketClient socketClient) {
        if (System.getenv("PROJECT_KEY") == null) return null;
        return new OpenStatService(socketClient);
    }

}
