# Ход матча: арена, старт, волны, конец

**Кратко:** игровой сервер — мультиарена. Арену создаёт `SCPArenaCreator` ([`SCPArenaCreator.java:42`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/SCPArenaCreator.java)) по запросу платформы, карта грузится асинхронно с сервера-генератора, старт даёт **таймер ожидания** (`TimerService`), а конец — проверка «жива ровно одна группа» в `GameService.updateState` ([`GameService.java:223`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)). Между старт и конец крутятся волны возрождения (`RebornService`).

## Хронология

```
IArenaController.setCreateHandler("SCP_NEW", SCPArenaCreator)      GameSCPModule.java:140
        │
        ▼  createArena(arenaData)
   выбор карты: metadata.mapPath → playerMetadata[CHOSEN_MAP] → mapConfig.defaultMap
   new GameSCPArena(plugin, arenaData, gameMap)     status ← WAITING_PLAYERS (Arena.initialize)
   mapService.requestLoadMap(arena, gameMap)        LoadingState ← LOADING_MAP
        │
        ▼  (сервер-генератор, см. map.md)
   GameSCPMapService.loadMap → lifecycleManager.onMapLoaded(arena)
        │      ├─ каждый GameLifecycle.preinitialize(arena)   ← здесь все подписки на EventContext
        │      └─ gameService.setLoadingState(arena, null)    ← экран загрузки снимается
        ▼
   TimerService.every(20 тиков): пока status == WAITING_PLAYERS
        ├─ updateTimer   → scp:timer-update клиенту
        └─ updateArenaStatus → по истечении gameService.startGame(arena)
        │
        ▼  startGame                                          GameService.java:135
   status ← STARTED; для каждого игрока: снять полёт, роль, бинды, нейм-теги
   roleService.teleportToSpawn(arena, players)
   lifecycleManager.onGameStart(arena)  → каждый GameLifecycle.initialize(arena)
   updatePlayers → scp:tab
        │
        ▼  во время игры
   RebornService.every(20): checkPlayers + checkReborn (волны)
        │
        ▼  updateState (по смерти / выходу)                   GameService.java:223
   жива ровно одна группа → removePlayer(WIN/LOSE) всем + endGame
        │
        ▼  endGame                                            GameService.java:156
   ended ← true; matchService.sendMatchData(...)
   context.after(200 тиков = 10 c) → ITransferService.transferBatch(players, lobbyRealm)
```

## Создание арены и выбор карты

`SCPArenaCreator.createArena` ([`:42-68`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/SCPArenaCreator.java)) ищет путь к карте по трём источникам в порядке:

1. `arenaData.getMetadata().get("mapPath")`;
2. **метаданные игрока** — первый игрок, у которого в `playerMetadata` есть ключ `MetadataKey.CHOSEN_MAP` ([`:49-57`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/SCPArenaCreator.java)); в лог пишется `Using chosen map {} from {}`;
3. `mapConfig.get().getDefaultMap()` с предупреждением `Map path is not set, using default: …`.

Путь уходит в `SCPMapService.read`, который принимает `classpath:` **и `https://tmpfiles.org/...`** (см. [`map.md`](map.md)). То есть источник карты в конечном счёте определяется данными, пришедшими вместе с созданием арены.

`playerMetadata` разбирается платформенным `GlobalSerializers.fromJson` с `com.google.common.reflect.TypeToken` ([`:37-38`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/SCPArenaCreator.java)) — Gson, не Jackson. В `GameSCPArena.getPlayerMetadata` ([`GameSCPArena.java:98-103`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)) те же данные читаются вручную через `JsonObject`. Обработчик создания зарегистрирован под именем **`"SCP_NEW"`** ([`GameSCPModule.java:140`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)).

## Состояние арены

`GameSCPArena` ([`GameSCPArena.java:32`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)) держит:

| Поле | Смысл |
|---|---|
| `maps: Multimap<String, BaseWorld>` | загруженные миры арены; `getMap()` отдаёт **первый по итератору** ([`:72-74`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)) |
| `scpPlayers: Map<UUID, SCPSessionPlayer>` | создаются в `addPlayer` через `computeIfAbsent` ([`:85`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)) |
| `gameMap: GameMap` | структура карты |
| `initializationTime` | момент создания арены — из него считается `playtime` игрока |
| `timerStart`, `loadingState`, `waveCount`, `activatedWarhead`, `warheadDetonation`, `ended` | состояние матча |
| `rebornData: WaveRebornData` | данные волн |
| `chats: EnumMap<ChatType, ChatData>` | чаты (`HUMAN`, `SCP` — [`ChatType.java:12`](../commons-plugin/src/main/java/dev/matswuuu/scp/chat/ChatType.java)) |

`getSpawnLocation()` — фиксированная точка `(0, 256, 0)` в мире `default_world` ([`:61-64`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)); это «предбанник», пока карта грузится.

`addPlayer` содержит `// TODO: Check for spectator player, return SpectatorPlayer` ([`:83`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/GameSCPArena.java)) — отдельного типа для наблюдателя пока нет.

## Экран загрузки

`LoadingState` ([`LoadingState.java:7`](../game-plugin/src/main/java/dev/matswuuu/scp/game/LoadingState.java)) — enum из **одного** значения `LOADING_MAP`. `GameService.updateLoadingState` ([`:122-133`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)) показывает Wada-экран с картинкой из `gameConfig.loadingImageUrl` и прогрессом… **случайным**: `RandomUtils.nextDouble(0.2, 0.8)` ([`:129`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)). Прогресс декоративный, реального процента загрузки нет.

Снимается экран установкой `loadingState = null` из `LifecycleManager.onMapLoaded` ([`LifecycleManager.java:39`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)).

## Таймер ожидания

`TimerService` ([`TimerService.java:14`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/timer/TimerService.java)) — единственный, кто вызывает `startGame`. Тик каждые 20 тиков, только при `status == WAITING_PLAYERS`.

Формула времени ожидания ([`:44-55`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/timer/TimerService.java)):

```
waitingTime = min(base, base * (maxPlayers - currentPlayers) * speedMultiplier)
```

то есть чем полнее арена, тем короче ожидание; при `currentPlayers == maxPlayers` результат 0 — старт на следующем тике. Конфиг — `scp.timer` (`TimerConfig{waitingTime, speedMultiplier}`).

Таймер стартует, когда игроков стало `>= minPlayers` из `ArenaInfo`, и **сбрасывается в 0, если стало меньше** ([`:69-79`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/timer/TimerService.java)). Пока `arena.getMap() == null` (мира ещё нет) `updateTimer` выходит сразу ([`:62`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/timer/TimerService.java)).

Клиенту уходит `scp:timer-update` как **сырой `ModTransfer`** (int/int/long/long: онлайн, требуется, начало, конец), а не JSON-payload ([`:81-86`](../game-plugin/src/main/java/dev/matswuuu/scp/arena/timer/TimerService.java)).

## Смерть, победа, конец

`GameService.updateState` ([`:223-247`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)):

1. работает только при `status == STARTED`;
2. рассылает обновление таба;
3. если `arena.isEnded()` — выходит;
4. `GameUtil.getAlive(arena)` даёт `Multimap<group → живые>`; если групп **не ровно одна** — выходит (в комментарии отмечено, что 0 бывает в тестовых играх с одним игроком);
5. победители — единственная живая группа, проигравшие — все остальные `SCPPlayers`;
6. каждому `removePlayer(...)` с `MatchResult.WIN`/`LOSE`, затем `endGame`.

`removePlayer` ([`:181-221`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)) собирает локализованную статистику и показывает Wada-`EndScreen`. **Порядок здесь важен и неочевиден:** таблица `formatted` заполняется из `statisticsMap` **до** того, как в неё кладётся `PLAYTIME` ([`:188-196`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)), а затем `PLAYTIME` добавляется в `formatted` отдельно уже отформатированным. Соответствие `MatchResult` → `EndStatus`: `WIN`→`WIN`, `LOSE`/`QUIT`→`LOSE`, `DRAW`→`NEUTRAL` ([`:204-208`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)).

`endGame` ([`:156-168`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)) ставит `ended`, планирует перевод всех в лобби-реалм через **10 секунд** и отправляет `MatchData`.

Обработка смерти `onPlayerDeathGameMode` ([`:85-110`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)): игрок переводится в `SPECTATOR`, дропы **пересоздаются вручную** в мире, инвентарь чистится, движение полностью разрешается, а само событие **отменяется** (`event.setCancelled(true)`) — то есть ванильной смерти не происходит, игрок остаётся «живым» для сервера, но в режиме наблюдателя.

### `GameService` не зарегистрирован как lifecycle

`GameSCPModule.registerEventListeners` регистрирует 22 lifecycle-объекта ([`:244-265`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)), но **`gameService` среди них нет** — он передаётся только внутрь `SpectateListener` ([`:246`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)). Значит `GameService.preinitialize` ([`:79-83`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)) никогда не вызывается, и обе подписки на `PlayerDeathEvent` не создаются, как и `onPlayerQuit` ([`:113-115`](../game-plugin/src/main/java/dev/matswuuu/scp/game/GameService.java)).

Практические следствия на ветке `0.0.1`: при смерти игрока не включается режим наблюдателя, дропы не переносятся, `updateState` не вызывается — **матч не завершается по выбиванию**. Единственный оставшийся путь к `removePlayer` — `RebornService.checkPlayers` ([`RebornService.java:76-84`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)), который помечает `LOSE` тем, кто мёртв и не может возродиться, но `endGame` оттуда не зовётся.

## Волны возрождения

`RebornService` ([`RebornService.java:32`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)), тик `every(20)`, только при `status == STARTED`.

`initialize` ([`:66-73`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)) заливает `rebornConfig.basePercent` в `WaveRebornData.probabilityMap` и назначает время первой волны как `now + waveTime`.

`checkReborn` ([`:87-102`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)):
- если следующая волна была бы `maxWave` — возрождение прекращается;
- при наступлении `nextWaveTime` инкрементируется `waveCount`, назначается следующая волна и вызывается `reborn`.

`reborn` ([`:104-…`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)) сначала **заново спавнит предметы карты** (`mapItemService.spawnItems(arena)`), потом определяет `rebornGroup` из `WaveRebornData` и возрождает мёртвых этой группы; для `mtf` состав волны берётся из `rebornConfig.mtfRebornWave` (упорядоченная карта роль → количество, где `-1` означает «все остальные»).

Прогресс достижения зон (`increaseOfficeReachPercent` / `increaseStreetReachPercent`, [`:265`, `:280`](../game-plugin/src/main/java/dev/matswuuu/scp/role/reborn/RebornService.java)) вызывается только из мёртвого `GameSCPMapService.updatePlayerStructures()` — то есть **не влияет ни на что**, см. [`map.md`](map.md).

Конфиг — `scp.reborn` (`RebornConfig{basePercent, waveTime, maxWave, mtfRebornWave, …}`).

## Данные матча

`GameMatchService` ([`GameMatchService.java:18`](../game-plugin/src/main/java/dev/matswuuu/scp/match/GameMatchService.java)) в конструкторе регистрирует capability `GetActiveMatchesPackage` и отвечает на него списком активных матчей ([`:34-39`](../game-plugin/src/main/java/dev/matswuuu/scp/match/GameMatchService.java)) — так лобби видит идущие игры.

`getMatchData(arena)` ([`:42-65`](../game-plugin/src/main/java/dev/matswuuu/scp/match/GameMatchService.java)) собирает `MatchData` ([`MatchData.java:13`](../commons-plugin/src/main/java/dev/matswuuu/scp/match/MatchData.java)):

| Поле | Источник |
|---|---|
| `arenaId` | `arena.getData().getId()` |
| `realm` | имя текущего реалма |
| `version` | поле `version` сервиса |
| `mapData` | `arena.getGameMap().getData()` |
| `players` | `MatchPlayerData{id, allRoles, statisticsMap, result}` по всем `SCPPlayers` |
| `warheadState` | `DISABLED` / `ACTIVATED` / `DETONATED` по `arena.isActivatedWarhead()` и `warheadDetonation` |
| `startTime` / `endTime` | `arena.getInitializationTime()` / `now` |

**`version` — это строковый литерал `"null"`.** `GameSCPModule` создаёт сервис как `new GameMatchService(IRealmService.get(), ISocketClient.get(), arenaController, "null")` ([`GameSCPModule.java:149-154`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)). В сохранённых матчах поле `version` будет содержать текст `null`, а не отсутствовать — при разборе данных это разные вещи.

`warheadState` считается по полям арены, но выставить их некому: `WarheadService` не создаётся (см. [`map.md`](map.md)), поэтому состояние всегда `DISABLED`.

Отправка — `SaveMatchDataPackage` через `socketClient.write(...)` **без namespace** ([`:68-70`](../game-plugin/src/main/java/dev/matswuuu/scp/match/GameMatchService.java)), в отличие от карт и очереди, где namespace передаётся явно.

`MatchData.SEQUENCE_NAME = "matches_sequence"` ([`MatchData.java:15`](../commons-plugin/src/main/java/dev/matswuuu/scp/match/MatchData.java)) — имя последовательности для `id`; сам `id` в `getMatchData` не заполняется, его присваивает приёмник.

## Что из игрового потока не подключено

Помимо `gameService`, в `game-plugin` есть классы, которые **нигде не создаются** (проверено grep `new <Class>(` по всему репозиторию):

| Класс | Что теряется |
|---|---|
| `WarheadService` | боеголовка: активация, детонация, экраны |
| `ContainerService` | контейнеры с предметами |
| `ItemHolderService` | держатели предметов на карте |
| `TunnelService` | туннели |
| `FirstAidManager` | аптечки |
| `TyingDeviceService` | связывание игроков (`PlayerState.TIED` ставить некому) |
| `AnimationService` | анимации |
| `StaminaService` (серверная) | стамина на сервере; клиентская в `game-mod` работает |
| `DebugMapService` | отладка карт |

Все, кроме `DebugMapService`, реализуют `GameLifecycle` и содержат готовые `preinitialize` с подписками — код написан, но в граф не включён.

## Связи

- Загрузка карты и `EventContext` — [`map.md`](map.md)
- Роли, назначение, спавн — [`roles.md`](roles.md)
- Порядок сборки графа `GameSCPModule` — [`architecture.md`](architecture.md)
- Очередь, из которой приходят игроки, и просмотр активных матчей — [`lobby.md`](lobby.md)
