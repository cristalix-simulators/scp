# Архитектура: модули, точки входа, порядок инициализации

**Кратко:** SCP — мультисерверная мини-игра на платформе Cristalix (12 Gradle-подпроектов). Четыре независимых процесса (лобби, игра, генератор карт, сервис очереди) плюс два клиентских мода. Серверная часть — Bukkit-плагины на Java 25, клиентская — моды на Java 8 под Cristalix EngineX. Общий каркас DI — **ручной**, без Spring: `AppModule` ([`commons-plugin/.../AppModule.java:3`](../commons-plugin/src/main/java/dev/matswuuu/scp/AppModule.java)) + `SCPPlugin.registerModule` ([`SCPPlugin.java:27`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)). Точка сборки графа для игровых серверов — `SCPModule.init()` ([`SCPModule.java:188`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)).

## Процессы и артефакты

| Процесс | Модуль | Главный класс | REALM_TYPE (prod) | Порт (prod) |
|---|---|---|---|---|
| Лобби | `lobby-plugin` + `lobby-mod` | `LobbySCPPlugin` | `SCPL` | 48100 |
| Игровая арена | `game-plugin` + `game-mod` | `GameSCPPlugin` | `SCPG` | 48101 |
| Генератор карт | `map-loader-plugin` | `MapSCPPlugin` | `SCPM` | 48102 |
| Сервис очереди | `queue-service` | `dev.matswuuu.scp.Main` | `SCPQ` | 48103 |

Главные классы плагинов объявлены в `plugin.yml` каждого модуля (`api-version: 1.12.2`, `depend: [CoreAPI]`, `load: POSTWORLD`).

## Слои модулей

```
              Java 8 (клиент + общее)          Java 25 (сервер)
              ────────────────────────         ──────────────────
  общее       commons ─────────────────────────────► commons-plugin
              cosmetics-data ──────────────────────►      │
              commons-game ─┐                            │
              commons-lobby ─┼───────────────────────────►│
                             │                            │
  клиент      commons-mod ◄──┘                     ┌──────┼──────┬──────────────┐
                │  │                               │      │      │              │
                ├──┴─► game-mod                game-plugin│  lobby-plugin  map-loader-plugin
                └────► lobby-mod                          │
                                                    queue-service (независим)
```

`commons` и `commons-*` (кроме `commons-plugin`) собираются под **Java 8**, потому что линкуются в клиентские моды. Полная карта модулей и артефактов — в [`../CLAUDE.md`](../CLAUDE.md).

## Каркас DI

Spring убран полностью (на HEAD `84f3a02` нет ни одного импорта `org.springframework`). Вместо него:

| Элемент | Роль |
|---|---|
| `AppModule` ([`AppModule.java:3`](../commons-plugin/src/main/java/dev/matswuuu/scp/AppModule.java)) | интерфейс с дефолтными `init()`/`destroy()` |
| `SCPPlugin.registerModule(T)` ([`SCPPlugin.java:27`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)) | добавляет модуль в набор и **сразу зовёт `init()`** |
| `SCPPlugin.onDisable()` ([`SCPPlugin.java:66`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)) | зовёт `destroy()` у всех модулей |

Модули хранятся в `HashSet` ([`SCPPlugin.java:20`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)) — **порядок `destroy()` не определён**. Порядок `init()` определяется только порядком вызовов `registerModule` в `init()` плагина, потому что `registerModule` инициализирует немедленно.

## `SCPPlugin.onLoad()` — правка платформы до старта

`onLoad()` ([`SCPPlugin.java:34-58`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)) `final`, переопределить нельзя. Он агрессивно выключает ванильные механики через статические поля NMS/Paper:

| Что выключено | Строка | Следствие |
|---|---|---|
| `MinecraftServer.DISABLE_TIME_UPDATE` | 35 | время суток не идёт |
| `DefaultChunkData.biome = EmptyChunkBiome`, `chunkLight = FixedChunkLight(15)` | 36-37 | чанки без биома, свет всегда 15 |
| `World.DISABLE_BLOCK_PHYSICS` | 39 | физика блоков не работает вообще |
| `Chunk.DISABLE_LIGHT_PROCESSING`, `PaperConfig.disableChunkLight` | 40, 42 | освещение не пересчитывается |
| `PaperConfig.savePlayerData = false` | 41 | инвентарь/позиция игрока **не сохраняются платформой** |
| `EntityHuman.DISABLE_ATTACK_CRIT`, `DISABLE_ATTACK_SWEEP` | 43-44 | нет критов и sweep-атаки |
| `Bukkit.getServer().clearRecipes()` | 46 | ни одного крафта |
| `maxHealth` = `Double.MAX_VALUE` (NMS + `SpigotConfig`) | 48-49 | здоровье не ограничено 1024 |
| `spawn-protection=0`, `allow-flight=true` | 53-57 | взаимодействие у спавна и полёт разрешены |

Плюс `jvm.options` несёт `-DDISABLE_ALL_WORLDS=true` — миры не грузятся автоматически.

## Порядок инициализации

### `LobbySCPPlugin.init()` ([`LobbySCPPlugin.java:15`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPPlugin.java))

1. `ObjectMapperModule` → `buildMapper()` — Jackson 3 `JsonMapper`
2. `LobbyConfigModule(objectMapper)` — читает и мержит все конфиги
3. `MongoModule(this, objectMapper, configModule.getMongoConfig())`
4. `WadaModule(this)` — UI-фреймворк
5. `LobbySCPModule(this, objectMapper, configModule)` — весь остальной граф
6. `Bukkit.setDefaultGameMode(ADVENTURE)`, `WorldUtil.disableWorld("world")`

### `GameSCPPlugin.init()` ([`GameSCPPlugin.java:14`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPPlugin.java))

То же, но без Mongo и **без** `disableWorld`/`setDefaultGameMode`: `ObjectMapperModule` → `GameConfigModule` → `WadaModule` → `GameSCPModule`.

### `MapSCPPlugin.init()` ([`MapSCPPlugin.java:19`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/MapSCPPlugin.java))

Особый случай — **никакого `SCPModule`**, только загрузчик карт:

1. `disable.watchdog=true`, `PaperConfig.enableWorldSave = true`, `serverAutoSave = false`, `autosavePeriod = 0` (строки 20-23)
2. `ObjectMapperModule` → `buildMapper()`
3. `new RootSCPMapService(objectMapper, new MapService(), this)` — **не через `registerModule`**, значит `destroy()` для него не вызовется

Из-за отсутствия `SCPModule` на этом сервере нет ни предметов, ни ролей, ни игроков — он только собирает и отдаёт карты. Единственный сервер, где включена запись мира на диск.

### `queue-service`: `Main.main()` ([`Main.java:5`](../queue-service/src/main/java/dev/matswuuu/scp/Main.java)) → `App.init()` ([`App.java:23`](../queue-service/src/main/java/dev/matswuuu/scp/App.java))

Standalone-процесс, не Bukkit. `MicroServicePlatform(1)` → `MicroserviceBootstrap.bootstrap` → регистрация `IRealmService`, `ITransferService`, `IMultiArenaService` в `CoreApi` → `QueueServiceImpl.init()`. Остановка — через shutdown hook на `App.destroy()` → `coreApi.stop()`.

`Main.main()` объявлен как `static void main()` — **без `String[] args`** (JEP 512, финализирован в Java 25).

## `SCPModule.init()` — порядок значим

Общий каркас игровых серверов ([`SCPModule.java:188-226`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)). Шаги в порядке выполнения:

| # | Строка | Действие | Зависит от |
|---|---|---|---|
| 1 | 192-193 | `new MapService()` регистрируется как `IMapService` в `CoreApi` | — |
| 2 | 195-198 | достаются `IRealmService`, `IPermissionService`, `ITabService`, `IBukkitCommanderService` | CoreAPI поднят платформой |
| 3 | 200 | `messageService = new MessageServiceImpl(plugin, objectMapper)` | objectMapper |
| 4 | 202-203 | `resourcePackService`, `permissionService` | configModule |
| 5 | 204 | **`registerControllers()`** (абстрактный) | — |
| 6 | 205 | `mapService = getMapService()` (абстрактный) | шаг 1 и 5 |
| 7 | 206 | `playerService = getPlayerService()` (абстрактный) | шаг 5 |
| 8 | 208 | `registerItemServices()` | шаги 3, 7 |
| 9 | 209 | `roleService = getRoleService()` (абстрактный) | шаги 5, 8 |
| 10 | 210 | **`registerBeans()`** (абстрактный) — основной граф подсистемы | всё выше |
| 11 | 212 | планируется `mapService::unloadIdleTmpMaps` каждые 12000 тиков (10 мин) | шаг 6 |
| 12 | 214 | `new RealmInitializer(realmService, configModule.getRealmConfig())` | шаг 2 |
| 13 | 221-223 | `registerEventListeners`, `registerMessageListeners`, `registerCommands` | шаг 10 |
| 14 | 225 | `RealmStatus.WAITING_FOR_PLAYERS` — сервер объявляет себя готовым | всё |

**Почему порядок нельзя менять.** `getMapService()` в игре ([`GameSCPModule.java:316`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)) использует `arenaController`, который создаётся в `registerControllers()` (шаг 5). `getRoleService()` ([`GameSCPModule.java:291`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)) использует `itemService` и `gameChatService` — первый появляется на шаге 8, второй на шаге 5. Переставить шаги 5-10 значит получить NPE.

Внутри `registerItemServices()` ([`SCPModule.java:146-176`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)) создаётся `ItemService`, 14 NBT-провайдеров, `ItemSelectMenu`, `DamageService`, `GunService`, `GrenadeService`, `HealingItemService`, `MicroHIDManager` и заводятся четыре повторяющиеся задачи: `healingItemService::activate` (каждые 20 тиков), `grenadeService::explode`, `gunService::tick`, `microHIDManager::shoot` (каждые 2 тика).

**Локальная переменная затеняет поле.** На строке 192 объявлена `IMapService mapService`, а поле класса — `SCPMapService mapService` ([`SCPModule.java:86`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)). Внутри `init()` до строки 205 `mapService` — это платформенный сервис, а не поле.

### Абстрактные точки расширения `SCPModule`

| Метод | Строка | Что реализуют game / lobby |
|---|---|---|
| `registerControllers()` | 108 | game: `arenaController` + `GameChatService`; lobby: `DonateService` |
| `registerBeans()` | 106 | основной граф |
| `getPlayerService()` | 110 | `GameSessionPlayerService` / `LobbyPlayerService` |
| `getRoleService()` | 112 | `GameRoleService` / `LobbyRoleService` |
| `getMapService()` | 120 | `GameSCPMapService` / `SCPMapService` |
| `getSCP207Manager()`, `getSCP268Manager()`, `getSCP428VManager()` | 114-118 | game: реальные реализации; **lobby: пустые заглушки** ([`LobbySCPModule.java:248-270`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)) |

Заглушки в лобби нужны потому, что `SCPModule.registerEventListeners` ([`SCPModule.java:130`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)) безусловно создаёт `SCPItemListener` со всеми тремя менеджерами — общий каркас тянет игровые предметы даже туда, где их нет.

### Виртуальные потоки

`SCPModule` держит `ScheduledExecutorService` на виртуальных потоках ([`SCPModule.java:101`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)): `Executors.newScheduledThreadPool(0, Thread.ofVirtual().factory())`. Гасится в `destroy()` через `shutdownNow()`. Всё, что идёт через `executor`, работает **вне главного потока Bukkit** — вызывать оттуда Bukkit API нельзя. Пример использования — обновление лидербордов в лобби ([`LobbySCPModule.java:158`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)).

## Блокирующая загрузка карты лобби

`LobbySCPModule.registerBeans()` ([`LobbySCPModule.java:136`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)) начинается с `BaseWorld.loadLatest(IMapService.get(), "SCP", "old-lobby").join()` — синхронное ожидание в главном потоке во время `onEnable`. Группа карт `"SCP"`, имя `"old-lobby"`. Дальше от этого `map` зависят `LocationProvider` для Wada, баннеры очереди, лутбоксы, целевые сущности и спавн.

## Связи

- Конфигурация и профили — [`configuration.md`](configuration.md)
- Обмен с клиентом и границы доверия — [`protocol.md`](protocol.md)
- Сборка и деплой — [`build-deploy.md`](build-deploy.md)
