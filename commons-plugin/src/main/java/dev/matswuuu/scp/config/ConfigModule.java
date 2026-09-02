package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.GitConfigProvider;
import dev.matswuuu.config.wada.WadaConfigModule;
import dev.matswuuu.config.wada.addons.WadaAddonsConfigModule;
import dev.matswuuu.scp.AppModule;
import dev.matswuuu.scp.SCPPlugin;
import dev.matswuuu.scp.config.donate.DonateConfig;
import dev.matswuuu.scp.core.realm.RealmConfig;
import dev.matswuuu.scp.permission.PermissionConfig;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.item.config.ItemConfig;
import dev.matswuuu.scp.resourcepack.ResourcePackConfig;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.stream.StreamSupport;

public abstract class ConfigModule implements AppModule {

    private final ObjectMapper objectMapper;
    private final String username;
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
    private ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    @Getter
    private WadaConfigModule wadaConfigModule;
    @Getter
    private WadaAddonsConfigModule wadaAddonsConfigModule;

    public ConfigModule(ObjectMapper objectMapper,
                        String username,
                        String token,
                        String gitUrl,
                        String branch) {
        this.objectMapper = objectMapper;
        this.username = username;
        this.token = token;
        this.gitUrl = gitUrl;
        this.branch = branch;
    }

    public ConfigModule(ObjectMapper objectMapper) {
        this(
                objectMapper,
                System.getenv("CONFIG_GIT_USERNAME"),
                System.getenv("CONFIG_GIT_TOKEN"),
                System.getenv("CONFIG_GIT_URL"),
                System.getenv("CONFIG_GIT_BRANCH")
        );
    }

    protected abstract String getDir();

    protected void registerConfigs(ConfigurationService service) {
        this.wadaConfigModule = new WadaConfigModule();
        wadaConfigModule.register(service);
        this.wadaAddonsConfigModule = new WadaAddonsConfigModule();
        wadaAddonsConfigModule.register(service);

        this.realmConfig = service.registerConfig(RealmConfig.class, "core.realm");
        this.permissionConfig = service.registerConfig(PermissionConfig.class, "scp.core.permission");
        this.resourcePackConfig = service.registerConfig(ResourcePackConfig.class, "scp.resourcePack");
        this.donateConfig = service.registerConfig(DonateConfig.class, "scp.core.donate");
        this.roleConfig = service.registerConfig(RoleConfig.class, "scp.role");
        this.itemConfig = service.registerConfig(ItemConfig.class, "scp.item");
        this.cosmeticsConfig = service.registerConfig(CosmeticsConfig.class, "scp.cosmetics");
    }

    @Override
    public void init() {
        ConfigFormatRegistry formatRegistry = ConfigFormatRegistry.defaultRegistry();
        this.configService = new ConfigurationService(objectMapper, formatRegistry);
        configService.registerProvider(new ClasspathConfigProvider("config", formatRegistry));
        configService.registerProvider(
                GitConfigProvider.builder()
                        .formatRegistry(formatRegistry)
                        .username(username)
                        .token(token)
                        .gitUrl(gitUrl)
                        .branch(branch)
                        .filter(path ->
                                path.getNameCount() == 3 ||
                                        (getDir().equals(path.getName(2).toString()) ||
                                                "common".equals(path.getName(2).toString()))
                        )
                        .build()
        );
        configService.setProfiles(SCPPlugin.PROFILE);
        registerConfigs(configService);
        configService.reload();
    }

}
