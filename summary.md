# Migration Summary: Spring → manual AppModule

## Objective
Finish Spring→manual `AppModule` migration in `cristalix/scp`. All scheduler/annotation conversions done. Remaining: `GameConfigModule`/`MapLoaderConfigModule`, `MapLoaderSCPModule`, `GameSCPModule` with full manual dependency graphs, plus resolving `GameRoleService`/`MessageServiceImpl`/`CooldownService` wiring.

## Important Details
- **Jackson decision RESOLVED: module infra is Jackson 3 (`tools.jackson`); map services migrated to match.** `SCPModule`/`ConfigModule`/`ObjectMapperModule`/`LobbyConfigModule`/`MessageServiceImpl` (from `dev.matswuuu.message:plugin:1.0.0-SNAPSHOT`) all use `tools.jackson`. `ObjectMapperModule` (commons-plugin `jackson/`) builds a Jackson 3 `JsonMapper` registering `VectorSerializer`/`VectorDeserializer` (array-form `[x,y,z]`), `ItemStackJsonSerializer`, `RealmIdDeserializer`, `ColorDeserializer` + mixins. Jackson 3.1.4's `JacksonAnnotationIntrospector` reads `com.fasterxml.jackson.annotation.*` (verified via `javap`), so map structure classes (`@JsonTypeInfo`, `@JsonSubTypes`) work unchanged.
- Migrated `SCPMapService`, `RootSCPMapService`, `GameSCPMapService` from `com.fasterxml.jackson.{databind,core.type}` → `tools.jackson.{databind,core.type}` (TypeReference lives in jackson-core 3.1.4). `commons-plugin` and `map-loader-plugin` compile clean (`EXIT=0`). Only `PlayerJoinArenaDataEventListener` still uses `com.fasterxml.jackson.core.type.TypeReference` — intentionally, as a type token for cristalix's `GlobalSerializers` (Jackson 2 based), unrelated to module mapper.
- `LobbySCPModule.getMapService()` now implemented: `new SCPMapService(objectMapper, mapService)`. Abstract-method error resolved; lobby-plugin compile fails ONLY on pre-existing errors (Spring `@Component`/`@PostConstruct` leftovers in `lobby/role/*`, `lobby/player/data/*` and unresolved `dev.matswuuu.sprukkit.*` imports since lobby-plugin declares no sprukkit dep).
- `SCPModule<T extends ConfigModule>` (commons-plugin `SCPModule.java`): ctor `(Plugin, ObjectMapper, T configModule)`; holds `plugin`, `executor` (virtual-thread ScheduledExecutorService), `objectMapper`, `configModule`; fields `messageService`, `permissionService`, `resourcePackService`, `itemService`, `itemSelectMenu`, `playerService`, `mapService` (IMapService), `damageService`, `healingItemService`, `grenadeService`, `gunService`, `microHIDManager`. Abstract: `registerBeans()`, `getPlayerService()`, `getSCP207Manager()`, `getSCP268Manager()`, `getSCP428VManager()`, `getMapService()`. `init()`: creates `MapService` (registers IMapService), then message/perm/resourcepack services, `registerItemServices()`, `registerBeans()`, schedules `getMapService()::unloadIdleTmpMaps` every 12000 ticks, `new RealmInitializer(realmService, configModule.getRealmConfig())`, registers listeners/commands, sets RealmStatus.WAITING_FOR_PLAYERS. Large commented-out block (worldService, donate, menus) remains — likely for future modules.
- sprukkit framework external: `dev.matswuuu.sprukkit:sprukkit-commons:0.0.8` (SocketHandler etc.) + `/home/matswuuu/IdeaProjects/cristalix/sprukkit/sprukkit-plugin/build/libs/sprukkit-plugin-0.0.10-plain.jar` (AbstractSpringPlugin, MessageService). `dev.matswuuu.message:plugin` is separate (Jackson 3 MessageServiceImpl). game-plugin declares no sprukkit dep → lobby/game compile fail with ~78-100 pre-existing errors. Only review-style verification possible for those.
- LSP diagnostics after edits: cascade errors (JDK symbol loss, unresolved `dev.matswuuu.sprukkit.*`, `dev.matswuuu.scp.util.*`) dominate; ignore unless file-specific error appears.
- **CooldownService ctor is `(CacheManager)`** (Spring `@EnableCaching` + Caffeine `CaffeineCacheManager` from `CacheConfiguration` in commons-plugin src/sprukkit) — still open for manual graph; `ItemCooldownService(CooldownService)` depends on it.
- **GameRoleService mismatch unconfirmed**: explicit ctor takes `RoleConfig`, calls `super(roleConfig)` where `RoleService(ConfigSupplier<RoleConfig>)` (commons).
- Map schemas: `commons-plugin/src/main/resources/config/rooms/` (`test-scheme.json`, `jungled-complex/scheme.json`); format mapGroup/mapName/schemes{id→type,pos1/pos2/pivot,anchors[].pos,zone,presetStructures[]{type,itemName,amount}}.
- Config YAMLs: game-plugin `config/scp/{chat,game,reborn,timer,warhead,role/scp-035,map/*,rejoin}.yml` + `config/sprukkit/*`; commons `config/scp/{scp,cosmetics/*}.yml`; legacy `configs/scp/{donate,role}.yml`.
- `LobbySCPPlugin.init()` order: `ObjectMapperModule` → `LobbyConfigModule(objectMapper)` → `MongoModule(this, objectMapper, mongoConfig)` → `WadaModule(this)` → `LobbySCPModule(this, objectMapper, configModule)`; also `WorldUtil.disableWorld("world")`.
- MapSCPPlugin (map-loader-plugin) extends SCPPlugin, init sets `disable.watchdog` + `PaperConfig.enableWorldSave`, no modules registered yet. GameScpPlugin (game-plugin) extends SCPPlugin, no-op.
- Git: branch `0.0.1`, HEAD `476c282 "."`, working tree has ~919 staged changes; `GameScpApplication.java` deleted via `git rm` (staged D); old `MapScpApplication`/`MapScpPlugin`/`LoadGameMapSocketListener` deleted earlier.
- LSP/bash bash output mangles identifiers; prefer `read`/`grep` tool output over bash echo for source inspection.

## Work State
### Completed
- All 23 scheduler/annotation conversions done (uniform pattern: drop `@Service`/`@Component`/`@Scheduled`/`@Async`/`@BukkitScheduled`/`@PostConstruct`/`@EnableConfigurationProperties`, replace `SchedulerService`/`AbstractSpringPlugin` with `Plugin`, use `Bukkit.getScheduler().runTask[Later](plugin, …)`, keep field order + `@RequiredArgsConstructor`): CorpseService, RebornService, GameMatchService (dropped `@Value`), SprukkitArenaControllerImpl (+MultiArenaConfiguration→Plugin), SCP268ManagerImpl, SCP428VManagerImpl, GameSCPMapService, AnimationService, PlayerDropItemSCP914EventListener, CamouflageManager, SCP939Manager, SCP106Manager, SCP096Manager, SCP049Manager, SCP173Manager, SCP343Manager, SCP035Manager, TimerService, DebugMapService, SCP914Manager, DoorService, ElevatorService, TyingDeviceService, FirstAidManager.
- Jackson 3 migration of 3 map services (see above); commons-plugin + map-loader-plugin compile clean.
- `LobbySCPModule.getMapService()` implemented.
- `GameScpApplication.java` git rm (staged D). Only remaining rg hits for SchedulerService/@Scheduled/@PostConstruct/@Async in game-plugin: deleted GameScpApplication + commented DebugMapService lines.
- Verified SprukkitArenaControllerImpl has no Spring leftovers (only TimeUnit for CacheBuilder.expireAfterWrite).
- Confirmed Jackson 2/3 coexist on Gradle cache (`com.fasterxml.jackson.core:jackson-databind` 2.x + `tools.jackson.core:jackson-databind` 3.x); jackson-databind 3.1.4 reads com.fasterxml annotations.

### Active
- (none blocked now)

### Blocked
- compile verification for lobby/game (sprukkit dep absent); lobby-plugin only pre-existing errors.
- `MessageServiceImpl` ctor for sprukkit's (Set<MessageSerializer>, Set<MessageDeserializer>) — but module uses dev.matswuuu.message's Jackson 3 one; not decompiled.
- CooldownService Caffeine wiring; GameRoleService RoleConfig mismatch.

## Next Move
1. Implement `GameConfigModule` (game-plugin) using `ConfigModule`-`ConfigSupplier` pattern: `scp.game`, `scp.chat`, `scp.reborn`, timer, warhead, `scp-035`, map, rejoin configs. Read `ConfigModule`/`ConfigSupplier` first (commons-plugin `config/`).
2. Implement `MapLoaderConfigModule` (map-loader-plugin) for rooms config.
3. Implement `MapLoaderSCPModule extends SCPModule` → `getMapService()` = `new RootSCPMapService(objectMapper, mapService)`; wire into MapSCPPlugin.init().
4. Implement `GameSCPModule` full manual graph (GameConfigModule, GameRoleService, MessageService, CooldownService, GameSCPMapService, etc.).
5. Resolve GameRoleService/MessageServiceImpl/CooldownService along the way; read full GameScpPlugin + GameService + GameSessionPlayerService ctors when building the graph.

## Relevant Files
- Modules: `commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java`, `lobby-plugin/.../lobby/{LobbySCPModule,LobbySCPPlugin}.java`, `map-loader-plugin/.../{MapSCPPlugin,RootSCPMapService}.java`, `game-plugin/.../GameScpPlugin.java`.
- Jackson: `commons-plugin/.../jackson/ObjectMapperModule.java`, `jackson/deserializer/VectorDeserializer.java`, map services `SCPMapService.java`, `RootSCPMapService.java`, `GameSCPMapService.java`.
- Config: `commons-plugin/.../config/ConfigModule.java`, `lobby-plugin/.../lobby/config/LobbyConfigModule.java`, rooms JSONs `commons-plugin/src/main/resources/config/rooms/*`.
- Graph sources: game-plugin `{corpse/CorpseService, role/reborn/RebornService, match/GameMatchService, role/GameRoleService, item/ItemCooldownService, game/GameService, chat/GameChatService, player/GameSessionPlayerService, map/GameSCPMapService, map/item/MapItemMenu, arena/configuration/SCPArenaConfiguration, item/scp/SCP207ManagerImpl}.java` + the 23 converted classes; `commons-plugin/src/sprukkit/configuration/cache/CacheConfiguration.java`; game-plugin `sprukkit/multiarena/arena/SprukkitArenaControllerImpl.java`; sprukkit jars under `~/.gradle/caches/modules-2/files-2.1/dev.matswuuu.sprukkit/`.
