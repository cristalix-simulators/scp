# Роли, состояния игрока и SCP-механики

**Кратко:** роль — запись в конфиге `scp.role`, описывающая здоровье, скорость, модель, стартовый инвентарь, доступные чаты и постоянные состояния. Базовый `RoleService` ([`RoleService.java:10`](../commons-plugin/src/main/java/dev/matswuuu/scp/role/RoleService.java)) умеет только искать роль по имени; вся логика — в наследниках: `GameRoleService` (назначение, применение, спавн) и `LobbyRoleService` (что игроку доступно и в каком приоритете). Механики конкретных SCP — семь менеджеров в `game-plugin/.../role/scp/` (плюс три предметных в `item/scp/`).

## Модель роли

`Role` ([`Role.java:17`](../commons-plugin/src/main/java/dev/matswuuu/scp/role/configuration/Role.java)):

| Поле | Дефолт | Смысл |
|---|---|---|
| `name` | — | уникальное имя, напр. `SCP-096-2`, `complex-guard` |
| `group` | — | крупная сторона: `scp`, `mtf`, `chaos` (см. `GameClass`) |
| `subgroup` | — | средний уровень: `SCP-096`, `MTF` |
| `health` | ≥1 | ставится и в `GENERIC_MAX_HEALTH`, и в текущее здоровье |
| `walkSpeed` | `0.2F` | клампится в `[0,1]` при применении |
| `damage` | 0 | `GENERIC_ATTACK_DAMAGE` |
| `canPickupItems` | `true` | |
| `spawnCorpse` | `true` | оставлять ли труп |
| `model` | — | `Model{path, entityScale}`: `.png` → скин, `.model` → bedrock-модель |
| `states` | пусто | `PlayerState`, выдаваемые **навсегда** |
| `disableMovements` | пусто | `FORWARD/BACKWARDS/LEFT/RIGHT/JUMP/SHIFT/SPRINT` |
| `chats` | пусто | доступные `ChatType` |
| `inventory` | пусто | `List<GameItem>{itemId, amount, probability}` |

**Три уровня группировки значимы по-разному:**
- `group` — по нему `DamageService.canDamage` запрещает friendly fire ([`DamageService.java:35-37`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java));
- `subgroup` — по нему ищутся спавн-точки на карте и пишется история ролей игрока;
- `name` — по нему роль находится в конфиге и назначается.

**`Role.NULL`** ([`Role.java:19-26`](../commons-plugin/src/main/java/dev/matswuuu/scp/role/configuration/Role.java)) — статическая заглушка с `name`/`group`/`subgroup` равными строке **`"null"`** и `health = 1`. Роль-заглушка попадает в те же кодовые пути, что настоящая, поэтому в статистике и логах строка `null` — это не отсутствие значения, а конкретная роль.

`RoleConfig` ([`RoleConfig.java:13`](../commons-plugin/src/main/java/dev/matswuuu/scp/role/configuration/RoleConfig.java)) кроме `roles` содержит:
- `possibleRoles: Set<PossibleRole>` — `record PossibleRole(double percent, Set<String> roles, boolean overflowTarget)` ([`PossibleRole.java:7`](../commons-plugin/src/main/java/dev/matswuuu/scp/role/configuration/PossibleRole.java)): квота на **группу ролей** как доля от числа игроков; `isOverflowTarget` помечает пул, в который уходят «лишние» слоты при дробных процентах (ожидается у группы SCP);
- `lastMatch` — за сколько последних матчей смотреть игру на роли;
- `minMatch` — порог числа игр, с которого учитывается винрейт.

## `StateMap` — самоистекающие состояния

`StateMap extends EnumMap<PlayerState, Long>` ([`StateMap.java:5`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/StateMap.java)), где значение — **абсолютное время снятия в epoch-ms**. Постоянное состояние ставится как `Long.MAX_VALUE` ([`GameRoleService.java:100`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)), временное — как `System.currentTimeMillis() + duration`.

Истечение проверяется **лениво, при чтении**: `get`, `containsKey`, `keySet` сначала удаляют просроченный ключ ([`StateMap.java:19-55`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/StateMap.java)). Отдельного тика очистки нет — значит состояние живёт в карте до первого обращения к нему.

```java
stateMap.put(PlayerState.GUN_RECHARGING, System.currentTimeMillis() + rechargeDuration);
if (stateMap.containsAnyKey(DISABLE_RECHARGE)) { … }   // commons-plugin/.../item/service/weapon/gun/GunService.java:175
```

**Ловушка:** `containsValue(Object value)` переопределён и приводит **значение** к `PlayerState` ([`StateMap.java:45-48`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/StateMap.java)) — вызов с настоящим значением (`Long`) даст `ClassCastException`. Метод в коде не используется, но выглядит рабочим.

`PlayerState` ([`PlayerState.java:10`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/PlayerState.java)) — 13 состояний. Особое — `SLOT_FOCUSED`: по комментарию в коде он отменяет `PlayerDropItemEvent`, `InventoryClickEvent`, `PlayerItemHeldEvent` и подобные, то есть «залипание» на предмете во время использования. У части состояний есть `localizedName` для HUD (`SCP_207`, `SCP_106_CORROSION`).

## Игрок на арене

`SCPPlayer` ([`SCPPlayer.java:13`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/SCPPlayer.java)) — интерфейс над `MetadataHolder` из Wada; `MAX_STAMINA = 500`. Реализация на арене — `SCPSessionPlayer` ([`SCPSessionPlayer.java:19`](../game-plugin/src/main/java/dev/matswuuu/scp/player/SCPSessionPlayer.java)), в лобби — `SCPGamePlayer`.

Заметное в `SCPSessionPlayer`:
- `setRole` **дописывает `role.getSubgroup()` в `allRoles`** ([`:69-72`](../game-plugin/src/main/java/dev/matswuuu/scp/player/SCPSessionPlayer.java)) — история всех ролей за матч, уезжает в `MatchPlayerData`;
- `getPlayer()` — `Bukkit.getPlayer(id)`, то есть `null` для оффлайнового; `getHealth()`/`setWalkSpeed()` на нём падают;
- `setHealth` клампит по `GENERIC_MAX_HEALTH` ([`:81-85`](../game-plugin/src/main/java/dev/matswuuu/scp/player/SCPSessionPlayer.java));
- `setStamina` пишет NBT игрока по **строковому литералу `"stamina"`** ([`:98`](../game-plugin/src/main/java/dev/matswuuu/scp/player/SCPSessionPlayer.java)) — ключа нет в реестре `SCPNBT`;
- статистика — `EnumMap<StatisticsKey, Long>`, четыре ключа инициализируются нулями в конструкторе ([`:49-52`](../game-plugin/src/main/java/dev/matswuuu/scp/player/SCPSessionPlayer.java)); полный набор ключей — `StatisticsKey` ([`StatisticsKey.java:8`](../commons-plugin/src/main/java/dev/matswuuu/scp/player/StatisticsKey.java)): `GAMES`, `WINS`, `LOSES`, `KILLS`, `DEATHS`, `DEALT_DAMAGE`, `RECEIVED_DAMAGE`, `PLAYTIME`, `LOBBY_PLAYTIME`.

## Назначение ролей на арене

`GameRoleService.assignRoles(players)` ([`GameRoleService.java:114-151`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)) вызывается **из `onPlayerJoin`** ([`:180-184`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)), то есть на каждое присоединение игрока к арене — для всех игроков сразу.

Алгоритм:
1. каждая запись `possibleRoles` — **общий пул** на всю категорию: базовая квота `floor(percent * totalPlayers + 1e-9)`; пул-получатель «лишних» слотов (`isOverflowTarget`, иначе группа SCP, иначе максимальный процент) получает остаток `totalPlayers − Σ прочих` — дробные хвосты (17.5 D-Класса, 3.5 SCP при 35 игроках → 17/8/5/**5**) всегда достаются SCP, а сумма квот равна числу игроков;
2. игроки с уже назначенной ролью (в т.ч. `chosenRole`, применяемый до распределения и не ограниченный квотами) списывают слот своего пула;
3. для остальных перебираются их `availableRoles` (предпочтения, пришедшие из лобби) и берётся первая, чей пул ещё не исчерпан;
4. если ни одна не подошла — случайная роль из overflow-пула; кик (`Could not assign any role`) остался только как предохранитель, когда overflow-пул отсутствует или исчерпан.

**Следствие механики:** `totalPlayers` берётся на момент вызова, поэтому лимиты пересчитываются при каждом входе, а уже выданные роли не отзываются. Игроки, зашедшие первыми, получают роли по заниженным лимитам.

Применение роли — `initializePlayerRole` ([`:91-112`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)): модель, **полная очистка `stateMap`**, постоянные состояния роли, `noDamageTicks = 0`, атрибуты урона и здоровья, скорость, запрет движений через `IDisplayService.sendMovementInput`, заполнение инвентаря, инициализация чатов.

`fillInventory` ([`:69-89`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)) чистит инвентарь, катит `probability` на каждый `GameItem` и разбивает `amount` на стеки по 64. Помечен `// todo: get player inventory settings (position of each item) for this role` — позиции слотов пока не учитываются.

## Спавн: провайдеры с приоритетом

`RoleSpawnLocationProvider` ([`RoleSpawnLocationProvider.java:9`](../game-plugin/src/main/java/dev/matswuuu/scp/role/RoleSpawnLocationProvider.java)) — `getSpawnLocations(arena, role)` + `getOrder()`.

`registerLocationProvider` сортирует список по `getOrder()` **по возрастанию** ([`GameRoleService.java:45-48`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)), а `teleportToSpawn` берёт **первый непустой** результат ([`:155-159`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)).

| Провайдер | `getOrder()` | Что даёт |
|---|---|---|
| `PointRoleSpawnLocationProvider` | `Integer.MIN_VALUE` | точки из карты: `GameMap.getSpawnLocations().get(role.getSubgroup())` |
| `SCP035Manager` | 0 (дефолт) | особые точки для `scp-035`, иначе пустой список |

**Порядок регистрации в `GameSCPModule` обманчив:** сначала регистрируется `scp035Manager`, потом `PointRoleSpawnLocationProvider` ([`GameSCPModule.java:216-217`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)), но сортировка ставит точечный провайдер первым. Спец-логика SCP-035 сработает только если на карте нет спавн-точек для подгруппы `scp-035`.

Если ни один провайдер не дал точек — `log.warn("No spawn locations found for role …")` и телепорта просто не будет ([`:160-163`](../game-plugin/src/main/java/dev/matswuuu/scp/role/GameRoleService.java)).

## Роли в лобби: приоритет и доступность

`LobbyRoleService.getAvailableRoles` ([`LobbyRoleService.java:25-35`](../lobby-plugin/src/main/java/dev/matswuuu/scp/role/LobbyRoleService.java)) отдаёт роли, которые (а) входят в `possibleRoles` и (б) либо не донатные, либо куплены игроком (`gamePlayer.getRoles()`).

`getSortedRoles` ([`:37-90`](../lobby-plugin/src/main/java/dev/matswuuu/scp/role/LobbyRoleService.java)) считает приоритет подгрупп:

```
priority(role) = (matches.size() - индекс последнего матча на роли) + (1 - winrate) * 75
```

затем суммирует по подгруппам, делит на число ролей в подгруппе (среднее) и сортирует по убыванию. Коэффициент `WEIGHT = 75.0` — локальная константа в методе ([`:44`](../lobby-plugin/src/main/java/dev/matswuuu/scp/role/LobbyRoleService.java)), не конфиг. Если матча на роли ещё не было, `lastIndex` = 0 ([`:53-54`](../lobby-plugin/src/main/java/dev/matswuuu/scp/role/LobbyRoleService.java)) — то есть новая роль получает максимальную «давность».

Смысл: чем давнее играл роль и чем хуже винрейт, тем выше приоритет — так распределение выравнивается.

## Менеджеры SCP

Все живут в `game-plugin/.../role/scp/`, регистрируются как lifecycle в `GameSCPModule` ([`:254-260`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)) и подписываются на события через `arena.getContext()` (см. [`map.md`](map.md) про `EventContext`).

| Менеджер | Тик | Механика | Константы |
|---|---|---|---|
| `SCP049Manager` | `every(10)` | оживление трупов в `SCP-049-2`; подписан на `PlayerFlexibleNpcInteractEvent` | `REVIVE_DURATION = 5s`, роль `scp-049-2-%s` |
| `SCP096Manager` | `every(10)` | ярость по попаданию в конус взгляда; подписан на `PlayerShootEntityEvent`, `EntityDamageByEntityEvent` (`LOWEST`) | `RAGE_DISTANCE = 32`, `RAGE_DURATION = 20s`, `RAGE_COOLDOWN = 20s`, `RAGE_SPEED = 0.4F` |
| `SCP106Manager` | `every(20)` | «карманное измерение»: увод игроков, урон внутри | `ATTACK_SPEED = 5s`, `DAMAGE = 5`, `ESCAPE_PLACES = 0.375` |
| `SCP173Manager` | `every(5)` мигание, `every(10)` урон и скорость | двигается, когда на него не смотрят; `EntityDamageByEntityEvent` | `BLINK_RADIUS = 32`, `BLINK_PERIOD = 5`, `BLINK_TIME = 1s`, `DAMAGE_RADIUS = 0.2` |
| `SCP343Manager` | `every(20)` | лечит всех в радиусе | `RADIUS = 6`, `HEAL = 3` |
| `SCP939Manager` | `every(10)` | подсветка близких игроков; реагирует на чат (`PlayerMultiChatEvent`) и смерть | `GLOW_DISTANCE = 2` |
| `SCP035Manager` | `every(20)` | урон носителю маски + маркеры целей, плюс спавн-провайдер | `DAMAGE = 1`, целевые роли: `scp-049`, `scp-096`, `scp-106`, `scp-939` |

Плюс предметные менеджеры SCP (`SCP207ManagerImpl`, `SCP268ManagerImpl`, `SCP428VManagerImpl`) — они описаны в [`items.md`](items.md).

### `SCP106Manager`: обработчики событий мертвы

`SCP106Manager` — **единственный класс на сервере, который использует `@EventHandler`, не реализуя `Listener`** ([`SCP106Manager.java:44`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java) — `implements GameLifecycle`). В `GameSCPModule` он проходит только через `lifecycleManager.registerLifecycle(scp106Manager)` ([`:259`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)), а `pluginManager.registerEvents` для него не вызывается.

Его `preinitialize` ставит **только** `context.every(20, _ -> damage())` ([`SCP106Manager.java:71-73`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)) и ни одной подписки. Значит пять помеченных `@EventHandler` методов — `onEntityDamageByEntity` ([`:202`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)), `onPlayerDeath` ([`:254`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)), `onPlayerTeleport` ([`:269`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)), `onPlayerAttemptTeleport` ([`:288`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)), `onPacketBlockChange` ([`:312`](../game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java)) — не вызываются. Из механики SCP-106 работает только периодический урон тем, кто уже в измерении, а попасть туда сейчас нечем.

Все остальные менеджеры используют `context.subscribe(...)` — это принятая в проекте конвенция; `@EventHandler` на арена-скоупном сервисе не работает по умолчанию.

## Как добавить роль

1. Запись в `commons-plugin/src/main/resources/config/scp/role.json` (структура `{"scp":{"role":{"roles":[…]}}}`).
2. Включить имя роли в какой-нибудь `possibleRoles`, иначе она не попадёт ни в лобби (`getAvailableRoles` фильтрует по ним), ни в назначение (лимит будет 0).
3. Спавн-точки — в схему карты (`spawnPoints` по **`subgroup`**, не по `name`).
4. Механика — новый lifecycle-сервис: создать в `GameSCPModule.registerBeans`, зарегистрировать `lifecycleManager.registerLifecycle(...)` и подписаться в `preinitialize` через `arena.getContext()`.

## Связи

- Урон, friendly fire, инвентарь роли — [`items.md`](items.md)
- Спавн-точки в схемах, `EventContext` — [`map.md`](map.md)
- Волны возрождения, трупы, конец матча — [`game-flow.md`](game-flow.md)
- Данные игрока между матчами (`RoleData`, винрейт) — [`lobby.md`](lobby.md)
