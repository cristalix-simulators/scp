package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.wada.WadaConfigModule;
import dev.matswuuu.config.wada.addons.WadaAddonsConfigModule;
import dev.matswuuu.scp.AppModule;
import dev.matswuuu.scp.SCPPlugin;
import dev.matswuuu.scp.config.donate.DonateConfig;
import dev.matswuuu.scp.core.realm.RealmConfig;
import dev.matswuuu.scp.config.rebirth.RebirthConfig;
import dev.matswuuu.scp.permission.PermissionConfig;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.item.config.ItemConfig;
import dev.matswuuu.scp.resourcepack.ResourcePackConfig;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public abstract class ConfigModule implements AppModule {

    private final ObjectMapper objectMapper;
    private final String token;
    private final String gitUrl;
    private final String branch;

    @Getter
    private ConfigurationService configService;

    @Getter
    private ConfigSupplier<RealmConfig> realmConfig;
    @Getter
    private ConfigSupplier<PermissionConfig> permissionConfig;
    @Getter
    private ConfigSupplier<ResourcePackConfig> resourcePackConfig;
    @Getter
    private ConfigSupplier<DonateConfig> donateConfig;
    @Getter
    private ConfigSupplier<RoleConfig> roleConfig;
    @Getter
    private ConfigSupplier<ItemConfig> itemConfig;
    @Getter
    private ConfigSupplier<RebirthConfig> rebirthConfig;
    @Getter
    private ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    @Getter
    private WadaConfigModule wadaConfigModule;
    @Getter
    private WadaAddonsConfigModule wadaAddonsConfigModule;

    public ConfigModule(ObjectMapper objectMapper,
                        String token,
                        String gitUrl,
                        String branch) {
        this.objectMapper = objectMapper;
        this.token = token;
        this.gitUrl = gitUrl;
        this.branch = branch;
    }

    public ConfigModule(ObjectMapper objectMapper) {
        this(
                objectMapper,
                System.getenv("CONFIG_GIT_TOKEN"),
                System.getenv("CONFIG_GIT_URL"),
                System.getenv("CONFIG_GIT_BRANCH")
        );
    }

    protected void registerConfigs(ConfigurationService service) {
        this.wadaConfigModule = new WadaConfigModule();
        wadaConfigModule.register(service);
        this.wadaAddonsConfigModule = new WadaAddonsConfigModule();
        wadaAddonsConfigModule.register(service);

        this.realmConfig = service.registerConfig(RealmConfig.class, "core.realm");
        this.permissionConfig = service.registerConfig(PermissionConfig.class, "sprukkit.core.permission");
        this.resourcePackConfig = service.registerConfig(ResourcePackConfig.class, "sprukkit.resourcePack");
        this.donateConfig = service.registerConfig(DonateConfig.class, "sprukkit.core.donate");
        this.roleConfig = service.registerConfig(RoleConfig.class, "scp.role");
        this.itemConfig = service.registerConfig(ItemConfig.class, "scp.item");
        this.rebirthConfig = service.registerConfig(RebirthConfig.class, "scp.reborn");
        this.cosmeticsConfig = service.registerConfig(CosmeticsConfig.class, "scp.cosmetics");
    }

    @Override
    public void init() {
        ConfigFormatRegistry formatRegistry = ConfigFormatRegistry.defaultRegistry();
        this.configService = new ConfigurationService(objectMapper, formatRegistry);
        configService.registerProvider(new ClasspathConfigProvider("config", formatRegistry));
        configService.setProfiles(SCPPlugin.PROFILE);
        registerConfigs(configService);
        configService.reload();
    }

}
