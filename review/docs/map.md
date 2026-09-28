# Карты: схемы, структуры, генерация

**Кратко:** карта не строится игровым сервером. Игровой сервер посылает JSON карты **отдельному серверу-генератору**, тот собирает мир из закешированных схематиков, копирует папку мира и отвечает пакетом; игровой сервер загружает готовый мир и «оживляет» структуры. Модель данных — пара «схема ↔ структура»: `MapScheme` ([`MapScheme.java:42`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/MapScheme.java)) описывает шаблон комнаты, `MapStructure` ([`MapStructure.java:51`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/MapStructure.java)) — её экземпляр на карте.

## Модель данных

```
GameScheme (файл схемы)                    GameMap (файл карты)
  mapGroup, mapName                          data: GameMapData{ path, schemeData{ name, path, previewImagePath } }
  schemes: Map<id → MapScheme>               sourceStructures: Set<MapStructure>   ← что и где ставить
                                             containers: Map<itemId → count>
        │                                          │
        └────────── по schemeId ───────────────────┘
                            ↓
                 MapStructure.init(scheme, arena)
                            ↓
              structureMap: hash блока → структура
```

| Класс | Файл | Роль |
|---|---|---|
| `GameScheme` | [`scheme/GameScheme.java:12`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/GameScheme.java) | `mapGroup`, `mapName`, `schemes: Map<String, MapScheme>` |
| `MapScheme` | [`scheme/MapScheme.java:42`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/MapScheme.java) | `pos1`/`pos2`/`pivot`, `anchors`, `zone`, `spawnPoints`, `items`, `presetStructures`, `occupiedBlocks` |
| `GameMap` | [`structure/GameMap.java:28`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/GameMap.java) | `sourceStructures` + рантайм-индекс `structureMap` |
| `MapStructure<T>` | [`structure/MapStructure.java:51`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/MapStructure.java) | `schemeId`, `pos`, `rotation` + рантайм `scheme`, `arena`, `minLoc`, `maxLoc` |

**Схема и структура связаны одной строкой `type`.** Оба иерархических корня объявляют `@JsonTypeInfo(property = "type")` и перечисляют подтипы **теми же самыми константами**: `@JsonSubTypes.Type(DoorScheme.class, name = DoorScheme.TYPE)` в `MapScheme` ([`:31`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/MapScheme.java)) и `@JsonSubTypes.Type(DoorStructure.class, name = DoorScheme.TYPE)` в `MapStructure` ([`:40`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/MapStructure.java)) — имя берётся из `DoorScheme.TYPE`, а не пишется руками. Добавляя новый вид объекта, регистрируй его в **обоих** списках, иначе десериализация свалится в `defaultImpl`.

10 видов: `default` (`MapScheme`/`MapStructure`), `SCP106Dimension`, `Door`, `Elevator`, `Container`, `ItemHolder`, `SCP914`, `WarheadActivation`, `WarheadDetonation`, `Street` (точные строки — в константах `TYPE` соответствующих классов).

Дополнительно схема хранит `metadataFields` — имена полей структуры, помеченных `@MetadataValue`. Список вычисляется рефлексией через `@StructureType(<класс структуры>)` на схеме ([`SCPMapService.java:230-237`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)).

### Ловушки модели

- **`setOccupiedBlocks` и `setMetadataFields` не заменяют, а дописывают** (`addAll`, [`MapScheme.java:75-77,85-87`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/MapScheme.java)). Повторный вызов накапливает.
- **`getOccupiedBlocks()` бросает исключение**, если набор пуст ([`MapScheme.java:80-83`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/scheme/MapScheme.java)) — геттер с валидацией; при сериализации незаполненной схемы получишь `IllegalArgumentException`, а не пустой массив.
- **`getScheme()` у структуры тоже бросает** до `init()` ([`MapStructure.java:89-91`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/MapStructure.java)).
- **`MapStructure.id` — случайный UUID на каждый экземпляр**, помечен `@JsonIgnore` ([`:53-54`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/MapStructure.java)). Он не переживает перезапуск и не совпадает между серверами; клиенту его сообщают в payload при спавне объектов.
- **`GameMap.containers` имеет захардкоженный дефолт** `scp-500:3`, `scp-207:3`, `scp-268:1` ([`GameMap.java:38-42`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/GameMap.java)) — карта без этого поля получит именно его.
- `GameMap.getStructure(String schemeId)` — линейный перебор всех структур ([`GameMap.java:56-61`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/structure/GameMap.java)); индекс по хешу блока есть только для `getStructure(int|Block|Block+Face)`.

## Откуда берётся JSON

`SCPMapService.read(path)` ([`SCPMapService.java:85-122`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) понимает два протокола:

| Префикс | Поведение |
|---|---|
| `classpath:` | `getResourceAsStream` от корня, `Validate.notNull` при отсутствии |
| `http:` / `https:` | `http` принудительно переписывается в `https` ([`:90`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)); **разрешён только хост `tmpfiles.org`** ([`:94-96`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)); все IP хоста проверяются на локальность/приватность — SSRF-защита ([`:98-107`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) |

Любой другой префикс — `IllegalArgumentException`.

Схемы в репозитории: `commons-plugin/src/main/resources/config/rooms/` — `test-scheme.json`, `test-scheme-old.json`, `test-map.json`, `jungled-complex/scheme.json`. Они **не проходят через `ConfigModule`**: это отдельный формат, читаемый напрямую по пути.

## Экспорт схемы через публичный файлообменник

`exportScheme(schemeConfig)` ([`SCPMapService.java:246-324`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) — обратная операция: по каждой схеме считает `occupiedBlocks` (все не-`AIR` блоки в объёме, относительно `pivot`), заполняет `metadataFields`, сериализует `Map<String, MapScheme>` и **выкладывает результат POST-запросом на `https://tmpfiles.org/api/v1/upload`** ([`:308-312`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)), возвращая ссылку на скачивание с подменой `.org/` → `.org/dl/` ([`:321`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)).

То есть геометрия карт уезжает на сторонний публичный хостинг без авторизации — это и есть механизм передачи схем между машинами (`read` умеет читать ровно с того же хоста). Ручная сборка multipart-тела ([`:294-306`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) — не библиотека, а `PrintWriter` с boundary-строкой.

Сериализация делается через `objectMapper.writerFor(new TypeReference<Map<String, MapScheme>>() {})` — с комментарием, что иначе Jackson не пишет поле `type` ([`:289-290`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)). `TypeReference` здесь из **`tools.jackson`** (Jackson 3).

## Кеш временных миров

`loadTmpMap(mapGroup, mapName, fn)` ([`SCPMapService.java:136-164`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) держит `Map<"group:name" → TmpLoadedMap>` и переиспользует уже загруженный мир, обновляя `lastAccess`. Простой мир выгружается через **1 час** (`TMP_MAP_MAX_IDLE_MILLIS`, [`:58`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/SCPMapService.java)) — проверка идёт в `unloadIdleTmpMaps()`, которую `SCPModule` планирует каждые **12000 тиков (10 минут)** ([`SCPModule.java:212`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)).

## Конвейер генерации карты

```
game-server                                     map-generator-server
───────────                                     ────────────────────
SCPArenaCreator
  └─ GameSCPMapService.requestLoadMap
       read(mapData.path) → jsonMap
       LoadingState.LOADING_MAP
       socket.write(SCP_NAMESPACE,
         RequestLoadGameMapPackage{arenaId, jsonMap,
                                   worldPath, offset=(0,100,0)})  ──────►  RootSCPMapService listener
                                                                            worldName = String.valueOf(jsonMap.hashCode())
                                                                            ├─ мир уже есть → copyWorld → LoadGameMapPackage ──┐
                                                                            └─ мира нет → создать, loadMap (схематики),        │
                                                                                          save, unloadWorld  (ответа НЕТ)      │
GameSCPMapService listener  ◄──────────────────────────────────────────────────────────────────────────────────────────────────┘
  Bukkit.getScheduler().runTask(plugin, …)   ← слушатель приходит из сетевого пула потоков
    найти arena по id в getActiveArenas()     ← только в следующем тике, на main thread
    loadMap(arena, worldName, offset)
    Bukkit.createWorld("arena/<worldName>")  → BaseWorld → arena.addWorld
    getGameScheme(schemeData.path) → gameMap.setScheme
    для каждой sourceStructure: initializeStructure (рекурсивно с presetStructures)
    lifecycleManager.onMapLoaded(arena)
```

**Почему ответ ищется не сразу в слушателе.** Ответ приходит в сетевом пуле потоков
(`JavaTaskScheduler` → `ExecutorService.execute`), а арену создаёт main thread: `requestLoadMap` пишет
запрос изнутри `createArena`, а ядро добавляет арену в список на несколько строк ниже. Готовый
преген-мир отдаётся примерно в ту же миллисекунду, что ушёл запрос, поэтому поиск арены прямо в
слушателе мог не найти её и выбросить нормальную карту. Переход на main thread этого не допускает:
задача не начнётся, пока текущий стек main thread не вернётся, а арена регистрируется в этом же стеке.

Якоря: [`requestLoadMap`](../game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java) — `GameSCPMapService.java:189-199`; слушатель генератора — `RootSCPMapService.java:52-78`; `copyWorld` — `RootSCPMapService.java:84-97`; слушатель игры — `GameSCPMapService.java:86-119`; `loadMap` — `GameSCPMapService.java:256-334`.

**Первый запрос карты не получает ответа.** В ветке «мира нет» ([`RootSCPMapService.java:65-76`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)) мир создаётся, сохраняется и выгружается, но `LoadGameMapPackage` **не отправляется** — он есть только в `copyWorld`. Ответ приходит лишь на повторный запрос, когда сгенерированный мир уже лежит на диске.

**Имя мира — `hashCode()` строки JSON** ([`RootSCPMapService.java:59`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)). Это 32-битный хеш, и для отрицательных значений имя папки начинается с `-`.

### Кеш схематиков

`loadScheme` ([`RootSCPMapService.java:139-180`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)) для каждой схемы сохраняет схематик в **четырёх поворотах** (`ROTATIONS = 0, 90, 180, 270`, [`:35`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)) в `/server/scheme-cache/<hash пути схемы>/<schemeId>-<rotation>`. Если каталог уже существует — шаг пропускается целиком ([`:141`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)).

**Кеш чистится на каждом старте.** `RootSCPMapService.init()` ([`:99-121`](../map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java)) делает `FileUtils.cleanDirectory(/server/scheme-cache)` и удаляет **все** папки миров из world-container. Том `./map-generator-server/scheme-cache:/server/scheme-cache` из `docker-compose.yml` переживает перезапуск контейнера, но его содержимое всё равно стирается при инициализации.

Аналогично `GameSCPMapService.init()` ([`:108-123`](../game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java)) создаёт пустой `default_world`, отключает и удаляет `world` и вычищает всё из `arena/`.

`Schematic` ([`commons-plugin/.../map/Schematic.java`](../commons-plugin/src/main/java/dev/matswuuu/scp/map/Schematic.java), 563 строки) — собственный формат: `saveLargeSchematic`/`loadLargeSchematic` бьют объём на куски по `CHUNK_SIZE = 128` и хранят по файлу на кусок. Повороты реализованы таблицами для каждого типа блока с направлением (`STAIRS_ROTATION`, `RAIL_ROTATION`, `VINE_ROTATION`, `rotateDoor`, `rotateButton`, `rotateLever`, `rotateBanner`, `rotateTrapdoor`, `rotateTripwire`, `rotateEndRod`) — то есть **поворот блочных данных сделан руками для каждого семейства блоков**; новый направленный блок надо туда добавлять.

## `EventContext` — арена-скоупный планировщик

Ключевой паттерн игрового сервера: у каждой арены есть `arena.getContext()` (`EventContext` из платформы), и **вся периодика и подписки на события живут в нём**, а не в глобальном планировщике Bukkit:

```java
@Override
public void preinitialize(GameSCPArena arena) {
    EventContext context = arena.getContext();
    context.every(10, _ -> update());                                  // каждые 10 тиков
    context.subscribe(PlayerDropItemEvent.class, this::onPlayerDropItem);
}
// game-plugin/.../map/scp914/SCP914Manager.java:316-323
```

Так подписаны `SCP914Manager`, `RebornService`, `SCP106Manager`, `SCP096Manager`, `SCP049Manager`, `SCP173Manager`, `SCP343Manager`, `SCP939Manager`, `SCP035Manager`, `GameChatService`, `CorpseService`, `TimerService`, `CamouflageManager`, `SCP207ManagerImpl`, `SCP428VManagerImpl`, `CancellableEventListener`, `SpectateListener`, `StatisticsListener`, `PlayerItemEventListener`, `GameService`. Преимущество — подписки автоматически ограничены жизнью арены; следствие — **сервис, не подписавшийся в `preinitialize`, не получает события вообще**.

Хуки даёт `LifecycleManager` ([`LifecycleManager.java:22`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)):

| Хук | Когда | Кто вызывает |
|---|---|---|
| `preinitialize(arena)` | карта загружена | `onMapLoaded` ([`:35-40`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)), затем `LoadingState` сбрасывается в `null` |
| `initialize(arena)` | игра стартовала | `onGameStart` ([`:42-46`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)) |
| `stop(arena)` | `ArenaTerminateEvent` | [`:48-54`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java) |
| `onPlayerJoin` / `onPlayerQuit` | `PlayerJoinArenaEvent` / `PlayerLeaveArenaEvent`, приоритет `MONITOR` | только для `PlayerGameLifecycle` ([`:56-80`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)) |

**Порядок вызова хуков не определён:** `gameLifecycles` — `HashSet` ([`LifecycleManager.java:24`](../game-plugin/src/main/java/dev/matswuuu/scp/lifecycle/LifecycleManager.java)). Двадцать `registerLifecycle` в `GameSCPModule` ([`:244-265`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)) выглядят упорядоченными, но обходятся в произвольном порядке. Взаимозависимости между `preinitialize` разных сервисов работать не обязаны.

## Что из карты реально подключено

Подключено в `GameSCPModule.registerBeans()` и зарегистрировано как lifecycle:

| Сервис | Что делает |
|---|---|
| `GameSCPMapService` | загрузка мира, поиск структуры по игроку/блоку |
| `DoorService` | двери: состояние, анимация, спавн на клиенте |
| `ElevatorService` | лифты (группировка по `linkId`, сортировка по `floor`) |
| `SCP914Manager` | SCP-914: режимы, рецепты, обработка выброшенных предметов |
| `MapItemService` | спавн предметов из `scheme.items` с учётом `probability` и условий |
| `MapItemMenu` | клиентское меню предметов карты (бинд на `H`) |
| `ObjectPermissionService` | проверка уровня доступа карты по NBT `access-level` предмета в руке |

**Не подключено — классы существуют, но нигде не создаются:**

| Класс | Пакет |
|---|---|
| `WarheadService` | `map/warhead/` |
| `ContainerService` | `map/item/container/` |
| `ItemHolderService` | `map/item/holder/` |
| `TunnelService` | `map/tunnel/` |
| `DebugMapService` | `map/` |

Все, кроме `DebugMapService`, реализуют `GameLifecycle` и содержат готовые `preinitialize` с подписками — но `new` для них нет ни в `GameSCPModule`, ни где-либо ещё. То есть боеголовка, контейнеры, держатели предметов и туннели на ветке `0.0.1` **не работают**. (См. также [`game-flow.md`](game-flow.md) — там же дальше про `FirstAidManager`, `TyingDeviceService`, `AnimationService`, `StaminaService`.)

## Двери и лифты: разрыв в проводке

`DoorService` подключён, но:

1. **`DoorService.update()` никто не вызывал.** Метод ([`DoorService.java:56-94`](../game-plugin/src/main/java/dev/matswuuu/scp/map/door/DoorService.java)) продвигает анимацию и в конце рассылает `scp:upd-door`; `handleDoor` ([`:147-153`](../game-plugin/src/main/java/dev/matswuuu/scp/map/door/DoorService.java)) кладёт структуру в `updatingDoors` и меняет логическое состояние. Поскольку `preinitialize` не заводил `context.every(...)` ([`:194-208`](../game-plugin/src/main/java/dev/matswuuu/scp/map/door/DoorService.java)), очередь `updatingDoors` не разбиралась — блоки оставались в состоянии, выставленном `updateInstantly`.
2. **`DoorService.onPlayerInteract` ни к чему не был подписан.** Класс не `Listener`, а `context.subscribe(PlayerInteractEvent.class, …)` для него не было. То же у `ElevatorService.onPlayerInteract` ([`:248`](../game-plugin/src/main/java/dev/matswuuu/scp/map/elevator/ElevatorService.java)). Сравни с `CamouflageManager`, который подписывается явно ([`CamouflageManager.java:103`](../game-plugin/src/main/java/dev/matswuuu/scp/item/camouflage/CamouflageManager.java)).
3. **`ElevatorService.updateElevators()`** ([`:93`](../game-plugin/src/main/java/dev/matswuuu/scp/map/elevator/ElevatorService.java)) тоже был без вызывающего.

Исправлено: в `preinitialize` обоих сервисов заведены `context.every(...)` (двери — каждые 3 тика, лифты — каждые 20) и `context.subscribe(PlayerInteractEvent.class, …)`. Тикер лифтов вызывает `updateElevatorPlayers`, который заменяет `elevator.players` игроками из области кабины — благодаря этому `getElevator(player)` и выбор этажа в `PlayerSelectElevatorFloorPayloadListener` работают.

Что работает: `preinitialize` ставит двери в `CLOSED` и заполняет `doorBlocks`, `initialize` рассылает клиенту `scp:spawn-doors` с баннерами и кнопками, лифты создаются и первый этаж открывается. Открывание руками — да.

## Уровни доступа

`ObjectPermissionService.hasEnoughPermission` ([`ObjectPermissionService.java:15-26`](../game-plugin/src/main/java/dev/matswuuu/scp/map/permission/ObjectPermissionService.java)) сравнивает `access-level` **предмета в главной руке** с `object.getAccessLevel()` интерфейса `PermissionedObject`. Никакого состояния у игрока нет: доступ считается по тому, что он держит в момент взаимодействия. Объект с уровнем 0 открыт всем, включая пустую руку.

## Поиск структуры по игроку

`GameSCPMapService.getStructure(Player)` ([`:211-223`](../game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java)) — линейный перебор всех структур арены с проверкой `isInAABB(minLoc, maxLoc)`. Отдельно `getScheme(Player)` ([`:226-244`](../game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java)) ищет по координатам **исходной** схемы (в мире-источнике), а не по размещённой структуре — это отладочный путь.

`updatePlayerStructures()` ([`:91-106`](../game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java)) помечен `// TODO: Run periodically using Arena#getContext` и **не вызывается ниоткуда**. Следствия: `SCPSessionPlayer.currentStructure` всегда `null` (единственное чтение — `WarheadService.java:62`, но и он не подключён), а `RebornService.increaseOfficeReachPercent` / `increaseStreetReachPercent` никогда не срабатывают.

## Связи

- Предметы, которые спавнит `MapItemService` — [`items.md`](items.md)
- Роли, спавн-точки (`scheme.spawnPoints` → `GameMap.getSpawnLocations`) — [`roles.md`](roles.md)
- Арена, `LoadingState`, старт игры — [`game-flow.md`](game-flow.md)
- Каналы `scp:spawn-doors`, `scp:spawn-elev`, `scp:914-*` — [`protocol.md`](protocol.md)
