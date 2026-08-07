# Лобби: очередь, данные игрока, косметика, лидерборды

**Кратко:** лобби — единственный процесс с базой данных. Он загружает и сохраняет профиль игрока в Mongo, отдаёт косметику и лутбоксы, считает приоритет ролей, ведёт лидерборды и **формирует метаданные, с которыми игрок уезжает на арену**. Граф — `LobbySCPModule` ([`LobbySCPModule.java:93`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)); очередь — `QueueServiceImpl` ([`QueueServiceImpl.java:32`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)).

## Сервисы, регистрируемые в `CoreApi`

`LobbySCPModule.registerBeans()` не только строит свой граф, но и **доставляет платформенные сервисы**, которых иначе нет ([`:128-155`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)): `IInvoiceService`, `ICouponsService`, `IPartyService` (`BukkitPartyService`), `ITransferService`, `IMultiArenaService`, `ILobbyService`. Игровой сервер их не регистрирует — он получает `IMultiArenaService` от платформы через `MULTIARENA_SERVER`.

Порядок значим: `map` (мир лобби) грузится **первым и блокирующе** ([`:136`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) — `BaseWorld.loadLatest(IMapService.get(), "SCP", "old-lobby").join()`), и от него зависят `LocationProvider` для Wada, баннеры очереди, лутбоксы, целевые сущности и точка спавна.

Периодика лобби:

| Что | Интервал | Где |
|---|---|---|
| `leaderboardService.updateLeaderboards(false)` | 1 минута, **виртуальный поток** `executor` | [`:158`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) |
| `LobbyPlayerService::incrementPlaytime` | 60 сек (1200 тиков) | [`:160`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) |
| `queueService::updateTotalOnline` | 60 сек | [`:173`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) |
| `queueBannerService::update` | 1 сек | [`:176`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) |

Предметы хотбара лобби берутся из `scp.lobby` → `LobbyConfig.items` по индексам слотов **0, 3, 8** ([`:213-231`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)): слот 0 — без действия, слот 3 — админ-панель по праву `scp.test-panel`, слот 8 — трансфер в реалм `HUB`. Слот 4 (меню косметики) закомментирован ([`:220-225`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)). Отсутствие любого из этих индексов в конфиге даст NPE на старте.

## Жизненный цикл игрока

```
PlayerDataLoadEvent  →  PlayerDataLoadEventListener        первый вход → SCPPlayerFactory.createPlayer
                          иначе objectMapper.convertValue(document.toMap(), SCPPlayerDocument) → .read()
                          player.setBungeePlayer(gamePlayer)
                          playerInitializer.initializeData(gamePlayer)      ← ПУСТОЙ метод
PlayerJoinEvent      →  PlayerJoinEventListener  →  initializePlayer(...)   здоровье, еда, ADVENTURE, ресурспак, HUD, бинды
ModLoadedEvent       →  ModLoadedEventListener   →  initializeMods(...)     надеть выбранную косметику
```

Якоря: [`PlayerDataLoadEventListener.java:31-56`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerDataLoadEventListener.java), [`PlayerJoinEventListener.java:19-23`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerJoinEventListener.java), [`ModLoadedEventListener.java:19-23`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/listener/ModLoadedEventListener.java), [`SCPPlayerInitializer.java:36-57`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/SCPPlayerInitializer.java).

**`initializeData` и `initializeNewPlayer` — пустые заготовки** ([`SCPPlayerInitializer.java:36-38`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/SCPPlayerInitializer.java), [`SCPPlayerFactory.java:25-27`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/SCPPlayerFactory.java)). Косметика надевается только по `ModLoadedEvent`, то есть **у игрока без мода она не применится**.

При ошибке загрузки данных игрок кикается с текстом исключения: `player.kickPlayer("Failed to load data: " + e.getMessage())` ([`PlayerDataLoadEventListener.java:54`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerDataLoadEventListener.java)).

## Профиль игрока и что реально сохраняется

`SCPGamePlayer` ([`SCPGamePlayer.java:16`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/SCPGamePlayer.java)) — реализация `SCPPlayer` для лобби, где почти все игровые методы — заглушки: `getRole()` возвращает `Role.NULL`, `getHealth()` — 0, `getMetadata()` — `Map.of()`, `setStamina`/`setTags` пустые.

| Поле | Сохраняется в Mongo? |
|---|---|
| `purchasedDonate`, `matches`, `roleDataMap`, `roles`, `topData`, `cosmetics`, `coins`, `xp` | **да** ([`SCPPlayerDocument.java:15-23`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/persistence/SCPPlayerDocument.java)) |
| `unbanTime` | **нет** |
| `chosenRole`, `chosenMap` | **нет** — живут только в сессии |
| `stateMap` | нет (помечено `// Session`) |

Маппинг ручной: `SCPPlayerDocument.write(player)` / `.read()` ([`:31-56`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/persistence/SCPPlayerDocument.java)). Добавив поле в `SCPGamePlayer`, надо не забыть про **оба** метода документа, иначе оно молча не переживёт выход.

Момент записи — `cacheUpdateHandler`, поставленный `MongoModule` ([`MongoModule.java:69-72`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)); он сериализует `gamePlayer.toDocument()` через Jackson 3 и **требует, чтобы игрок был онлайн** — иначе `IllegalStateException("Player not found")` ([`:39-41`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)). Подробности подключения — [`configuration.md`](configuration.md).

### `RoleData` и винрейт

`RoleData` ([`RoleData.java:12`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/RoleData.java)) хранит `Map<MatchResult, Integer> games` и `lastMatchId` (дефолт `-1`).

`getWinrate()` ([`:37-43`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/RoleData.java)): 0 при нуле побед, 1 при нуле поражений, иначе `wins / (wins + loses)` — ничьи и выходы в знаменатель не попадают.

**`getTotalGames()` возвращает `games.size()`** ([`:17-19`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/RoleData.java)) — то есть количество различных ключей `MatchResult` (максимум 4), а не сумму игр. Кто на это опирается, получит не то, что ожидает.

## Очередь

`QueueServiceImpl` ([`QueueServiceImpl.java:32`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)) не держит очередь сам — она живёт в `queue-service`, а лобби обменивается с ним пакетами в namespace `SCP_NAMESPACE`.

| Направление | Пакет |
|---|---|
| лобби → сервис | `PlayersJoinQueueEvent`, `PlayersLeaveQueueEvent` |
| сервис → лобби | `QueuesUpdateEvent` (capability с `notification(true)`, [`:90-96`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)) |

Локальное состояние — `Table<arenaName, arenaType, QueueData> activeQueues` ([`:36`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)), обновляется из `QueuesUpdateEvent`: `Action.JOIN` добавляет, всё остальное — трактуется как выход ([`:97-127`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)).

### Размер арены зависит от онлайна

`queuePropertiesProvider` ([`:44-64`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)) считает `initPlayers` — при каком числе игроков создавать арену:

- если `arenaProperties.getType()` **содержит подстроку `"TEST"`** — берётся `initPlayers` из конфига как есть;
- иначе: `percent = total / (total + 1500)`, дальше easeInOutQuad, и `initPlayers = min + (max - min) * scale`.

`total` — сумма `currentPlayers` по всем реалмам, **делённая на 2** ([`:80-87`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)), обновляется раз в минуту. Константа 1500 и деление на 2 — литералы в коде, не конфиг.

### Точки входа в очередь

| Триггер | Как |
|---|---|
| NPC | `PlayerFlexibleNpcInteractEvent` у NPC с метаданными `arenaName` + `arenaType` ([`QueueEventListener.java:53-61`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/listener/QueueEventListener.java)) |
| Предмет | правый клик по предмету с NBT `scp = "game-selection"` → жёстко `joinQueue(..., "SCP_NEW", "GAME", true)` ([`:64-73`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/listener/QueueEventListener.java)) |
| Автовход | при `PlayerJoinEvent`, если в профиле есть свойства `queue.targetName` + `queue.targetType` ([`:96-105`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/listener/QueueEventListener.java)) |
| Команда | `/queue` (`QueueCommand` + `JoinQueueCommand`/`LeaveQueueCommand`/`GetQueueListCommand`) |

Выход — `PlayerQuitEvent` (без партии) и Wada-`PlayerLeaveQueueEvent` (с партией) ([`:40-50`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/listener/QueueEventListener.java)).

Партия: в очередь уезжает вся партия, **только если запросивший — лидер** ([`QueueServiceImpl.java:130-145`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)); иначе один игрок. Забаненные отфильтровываются `QueueBanService.filterPlayers` и получают сообщение о разбане ([`:154-160`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)).

## Передача данных на арену

Это ключевая граница между лобби и игрой. `QueueServiceImpl.joinQueue` для каждого игрока вызывает **отменяемое** `PlayerJoinQueueEvent` и собирает `event.getTransferMetadata()` в `Map<UUID, Map<String,String>> playerData` ([`:172-186`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)), который уезжает в `PlayersJoinQueueEvent`.

Заполняет метаданные `QueueEventListener.onJoinQueue` ([`:76-93`](../lobby-plugin/src/main/java/dev/matswuuu/scp/queue/listener/QueueEventListener.java)):

| Ключ (`MetadataKey`) | Строка | Когда ставится |
|---|---|---|
| `CHOSEN_ROLE` | `scp.chosenRole` | если у игрока задан `chosenRole` |
| `ROLES` | `scp.roles` | иначе — отсортированный по приоритету список подгрупп (JSON через `GlobalSerializers`) |
| `CHOSEN_MAP` | `scp.chosenMap` | если у игрока задан `chosenMap` |
| `COSMETICS` | `scp.cosmetics` | читается на арене; в этом листенере не ставится |
| `TARGET_QUEUE_NAME` / `TARGET_QUEUE_TYPE` | `queue.targetName` / `queue.targetType` | свойства профиля, не метаданные очереди |

Точные строки — [`MetadataKey.java:8-13`](../commons-plugin/src/main/java/dev/matswuuu/scp/util/MetadataKey.java).

На арене их читает `PlayerJoinArenaDataEventListener` ([`PlayerJoinArenaDataEventListener.java:117-133`](../game-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerJoinArenaDataEventListener.java)): `freezePlayer` (ADVENTURE, полёт со скоростью 0, движение запрещено, `noDamageTicks = MAX_VALUE`), затем `setRole` и `setCosmetics` из `arena.getPlayerMetadata()`.

**Ловушка:** `setRole` ([`:60-72`](../game-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerJoinArenaDataEventListener.java)) при отсутствии `scp.chosenRole` безусловно делает `playerMetadata.get(MetadataKey.ROLES).getAsString()`, а `playerMetadata` по умолчанию — пустой `JsonObject` ([`:129`](../game-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerJoinArenaDataEventListener.java)). Игрок, попавший на арену без метаданных (например, прямым трансфером), даёт NPE.

`chosenMap` — по комментарию в коде «принудительно поставленная **ссылка** на карту; если в игре несколько игроков с установленной картой, выберется случайный» ([`SCPGamePlayer.java:40-45`](../lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/SCPGamePlayer.java)). Дальше эта строка идёт в `SCPMapService.read`, который умеет тянуть карту с `https://tmpfiles.org/...` — см. [`map.md`](map.md).

## Косметика

`CosmeticsService` ([`CosmeticsService.java:16`](../commons-plugin/src/main/java/dev/matswuuu/scp/cosmetics/CosmeticsService.java)) живёт в `commons-plugin` и используется и в лобби, и на арене. Конфиг — `scp.cosmetics` (6 файлов: `cosmetics.json`, `auras.json`, `particles.json`, `sounds.json`, `tags.json`, `loot-box.json`).

Структура: `CosmeticsCategory` → `CosmeticsItem`, плюс отдельная карта `CosmeticsProperties` на каждый `CosmeticsType`. Обработчики регистрируются на тип ([`LobbySCPModule.java:180-182`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) и аналогично в игре): `AURA`, `PARTICLE`, `TAG`. Типы `SOUND` и прочие из `CosmeticsType` обработчика **не имеют** — в лобби и в игре регистрируются ровно три.

`equipItem` ([`:76-…`](../commons-plugin/src/main/java/dev/matswuuu/scp/cosmetics/CosmeticsService.java)) кидает исключение, если предмет, категория или свойства не найдены — то есть косметика с опечаткой в имени валит вызывающий код, а не игнорируется.

Поиск предмета — линейный проход по всем категориям (`getItem`, `getCategoryByItem`); индекса нет.

Покупка, лутбоксы и их дыры в проверках — [`protocol.md`](protocol.md).

**`DonateService` — полная заглушка** ([`DonateService.java:5-13`](../lobby-plugin/src/main/java/dev/matswuuu/scp/donate/DonateService.java)): `isDonate` всегда `false`, `getDiscount` всегда `0`. Следствия: `LobbyRoleService.getAvailableRoles` фактически не фильтрует донатные роли (все считаются бесплатными), а скидка в лутбоксах всегда нулевая.

## Лидерборды

`LeaderboardService` ([`LeaderboardService.java:25`](../lobby-plugin/src/main/java/dev/matswuuu/scp/leaderboard/LeaderboardService.java)) в конструкторе создаёт и регистрирует `MongoPlayerStatisticService` как `IPlayerStatisticService`, затем строит доски по конфигу `scp.leaderboard`.

Доска привязывается к объекту мира Wada по `boardKey`, и **если объект не найден — конструктор бросает `IllegalStateException`** ([`:46-48`](../lobby-plugin/src/main/java/dev/matswuuu/scp/leaderboard/LeaderboardService.java)), то есть неверный ключ в конфиге ломает старт лобби.

Реакция на релоад — двухаргументный `leaderboardConfig.onReload(this::removeLeaderboards, this::addLeaderboards)` ([`:39`](../lobby-plugin/src/main/java/dev/matswuuu/scp/leaderboard/LeaderboardService.java)): сначала снести, потом собрать заново.

Конфиг `leaderboard.json` содержит и `wada.board.boards` (описание физических досок), и `scp.leaderboard` (что на них показывать), причём часть значений задана только в профиле `prod`.

## Админка и прочее

- `AdminService.openPanel` ([`AdminService.java:32-…`](../lobby-plugin/src/main/java/dev/matswuuu/scp/admin/AdminService.java)): с правом **`scp.admin-panel`** показывает данные всех онлайн-игроков, без права — только свои. Открывается предметом слота 3, для которого требуется право **`scp.test-panel`** ([`LobbySCPModule.java:217`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java)) — два разных права на один путь.
- `TargetEntityService` + `InventoryService` + `TargetEventListener` — интерактивные сущности лобби (конфиг `scp.target`), открывают `itemSelectMenu`.
- `MatchService` + `ActiveMatchMenu` — просмотр активных матчей: лобби спрашивает игровые серверы пакетом `GetActiveMatchesPackage` (см. [`game-flow.md`](game-flow.md)).
- Команды лобби: `/coins` (`AddCoinsCommand`, `GetCoinsCommand`), `/xp`, `/queue`, `/role` (`SetRoleCommand`, `GetRoleCommand`), `/map` (`SetMapCommand`), `/leaderboard`, `/spectate` — регистрация в [`LobbySCPModule.java:307-314`](../lobby-plugin/src/main/java/dev/matswuuu/scp/LobbySCPModule.java) и рядом.

## `queue-service`

Отдельный процесс без Bukkit ([`architecture.md`](architecture.md)). Хранит очереди и решает, когда создавать арену: получив достаточное число игроков, пишет `ArenaCreatePacket(arenaName, arenaType, waitingPlayers, players)` ([`queue-service/.../QueueServiceImpl.java:119`](../queue-service/src/main/java/dev/matswuuu/scp/queue/QueueServiceImpl.java)).

**Пакеты и DTO очереди продублированы**: `dev.matswuuu.multiarena.data.queue.*` и `dev.matswuuu.multiarena.event.*` существуют и в `commons-plugin`, и в `queue-service` под одинаковыми полными именами (6 классов). Модули не зависят друг от друга, поэтому конфликта classpath нет — но правка одной копии без второй разъедет протокол.

В `queue-service/.../QueueServiceImpl.java:46-48` остались три подряд `System.out.println(App.NAMESPACE)`.

## Связи

- Подключение к Mongo, env, профили — [`configuration.md`](configuration.md)
- Приоритет ролей (`getSortedRoles`) — [`roles.md`](roles.md)
- Что происходит с игроком после трансфера — [`game-flow.md`](game-flow.md)
- Каналы косметики и лутбоксов, отсутствие проверок — [`protocol.md`](protocol.md)
