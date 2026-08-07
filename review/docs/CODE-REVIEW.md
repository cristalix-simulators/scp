# Код-ревью SCP

Ветка `0.0.1`, коммит `84f3a02`, дата 2026-08-07.
Статический анализ; сборка и тесты не запускались — правило из [`../CLAUDE.md`](../CLAUDE.md) («не запускать без разрешения»), плюс зависимости лежат в приватном `repo.c7x.dev` и локально отсутствуют.
Код **не изменялся** — это рекомендации.

Формат находки: **severity · `file:line` · суть · сценарий · причина · фикс · уверенность**.
Severity: 🔴 critical · 🟠 high · 🟡 medium · ⚪ low/info.

## Сводка

| # | Sev | Кратко | Файл |
|---|---|---|---|
| S1 | 🔴 | `/item give` без права — любой игрок выдаёт себе любой предмет | `commons-plugin/.../item/command/ItemCommand.java:10` |
| E1 | 🔴 | Косметика покупается бесплатно, битое имя попадает в `purchased` | `lobby-plugin/.../BuyCosmeticsPayloadListener.java:36` |
| E2 | 🔴 | Донат-лутбоксы выдают награды без оплаты | `lobby-plugin/.../CosmeticsLootBoxMenu.java:114` |
| D1 | 🔴 | Результаты матчей не сохраняются: приёмник не создан и пуст | `lobby-plugin/.../match/MatchService.java:18` |
| S2 | 🟠 | `scp:item-select` выдаёт предмет по запросу клиента без проверок | `commons-plugin/.../ItemSelectPayloadListener.java:23` |
| S3 | 🟠 | `/arena-tp-all` без права — стянуть всех игроков арены к себе | `game-plugin/.../ArenaTpAllCommand.java:15` |
| B1 | 🟠 | `gameService` не зарегистрирован — матч не завершается, смерть не обрабатывается | `game-plugin/.../GameSCPModule.java:244` |
| B2 | 🟠 | `SCP106Manager` помечен `@EventHandler`, но не `Listener` | `game-plugin/.../SCP106Manager.java:44` |
| B3 | 🟠 | Двери/лифты/контейнеры не реагируют на клик и не анимируются | `game-plugin/.../map/door/DoorService.java:56` |
| B4 | 🟠 | 9 сервисов `game-plugin` не создаются нигде | `game-plugin/.../map/warhead/WarheadService.java:1` |
| C1 | 🟠 | Лидерборды дергают Bukkit API из async-стадии `CompletableFuture` | `lobby-plugin/.../LeaderboardService.java:144` |
| D2 | 🟠 | Приоритет ролей вырожден: у всех подгрупп вес 75 | `lobby-plugin/.../LobbyRoleService.java:58` |
| E3 | 🟠 | `amount` лутбокса из пакета клиента не валидируется | `lobby-plugin/.../CosmeticsLootBoxMenu.java:98` |
| B9 | 🟠 | Мгновенное лечение применяется без списания предмета | `commons-plugin/.../HealingItemService.java:63` |
| B15 | 🟡 | События урона вызываются, отмена игнорируется | `commons-plugin/.../DamageService.java:53` |
| C2 | 🟡 | Гонка на `leaderboards` между `/config` и виртуальным потоком | `lobby-plugin/.../LeaderboardService.java:59` |
| B5 | 🟡 | Первый запрос генерации карты остаётся без ответа | `map-loader-plugin/.../RootSCPMapService.java:65` |
| B6 | 🟡 | Клиент шлёт скаляр, сервер ждёт объект — 2 канала | `commons-mod/.../ItemSelectMenu.java:111` |
| B14 | 🟡 | NPE при входе на арену без метаданных | `game-plugin/.../PlayerJoinArenaDataEventListener.java:64` |
| D3 | 🟡 | Сохранение профиля падает, если игрок уже оффлайн | `lobby-plugin/.../MongoModule.java:39` |
| S4 | 🟡 | SCP-914 запускается по id из пакета без проверки дистанции | `game-plugin/.../SCP914StartPayloadListener.java:24` |
| B7 | 🟡 | `CosmeticsParticleService` в моде не зарегистрирован | `commons-mod/.../SCPMod.java:68` |
| B8 | 🟡 | `currentStructure` всегда `null`, прогресс зон не растёт | `game-plugin/.../GameSCPMapService.java:91` |
| S5 | ⚪ | Карта арены выбирается по строке из метаданных игрока | `game-plugin/.../SCPArenaCreator.java:49` |
| B10 | ⚪ | Версия матча — строковый литерал `"null"` | `game-plugin/.../GameSCPModule.java:153` |
| B11 | ⚪ | Проверка уникальности NBT-ключей через `assert`, дубль уже есть | `commons/.../SCPNBT.java:96` |
| B16 | ⚪ | `/config` глотает исключение без записи в лог | `commons-plugin/.../ReloadConfigCommand.java:24` |
| B12 | ⚪ | Серверный `RoleData.getTotalGames()` считает ключи, а не игры | `lobby-plugin/.../player/data/RoleData.java:17` |
| B13 | ⚪ | `StateMap.containsValue` бросает `ClassCastException` | `commons-plugin/.../StateMap.java:47` |
| D4 | ⚪ | `chosenRole`/`chosenMap`/`unbanTime` не сохраняются | `lobby-plugin/.../SCPPlayerDocument.java:15` |

## Что проверялось

- **Граница доверия:** все 14 отправок клиент→сервер и их обработчики (реестр каналов — `SCPChannel`), метаданные, приезжающие с игроком из лобби на арену, источники JSON карт.
- **Пути ценностей:** покупка косметики, лутбоксы, монеты/xp, выдача предметов (команды, меню, спавн на карте, инвентарь роли).
- **Конкурентность:** блокирующие `.join()`/`.get()`, работа на виртуальном `executor`, общее изменяемое состояние, стадии `CompletableFuture` относительно главного потока.
- **Персистентность:** `MongoModule`, `SCPPlayerDocument`, путь результатов матча от арены до лобби.
- **Права:** все 32 класса команд на наличие `setPermission`, права в коде (`hasPermission`), захардкоженные UUID.
- **Обработка ошибок:** пустые и «глотающие» `catch`, `@SneakyThrows`, NPE-пути.
- **Расхождение имени и поведения:** сервисы, чьё имя обещает работу, которой нет.

## Что НЕ проверялось

- **Внутреннее поведение платформенных библиотек** (`dev.matswuuu.{config,message,world}`, `gg.cristalix.{wada,enginex}`, `ru.cristalix.core`) — исходников и jar на машине нет. Везде, где вывод зависит от них, уверенность понижена и это сказано в находке.
- **Динамика:** ничего не запускалось. Все сценарии отказа выведены из кода.
- **Клиентские моды** разобраны только в части протокола и регистрации бинов; UI-логика `lobby-mod/cosmetics/**` и `lobby-mod/simulator/**` не ревьюилась.
- **`Schematic.java`** (563 строки таблиц поворота блочных данных) — корректность отдельных таблиц поворота не проверялась.
- **Ассеты и локали** (`resources/**`, `localization/en_US.json`).
- **Конфиги как данные:** значения балансных JSON (урон, кулдауны, вероятности) на осмысленность не проверялись.

---

## Безопасность и права

### S1 🔴 `/item` и все её подкоманды не требуют прав

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/item/command/ItemCommand.java:10`, `ItemGiveCommand.java:21-24`, `ItemMenuCommand.java:16-19`, `ItemListCommand.java`
**Сценарий:** обычный игрок на игровом сервере или в лобби пишет `/item give <свой_ник> mgfr0 64` → получает 64 единицы любого предмета из конфига, включая оружие. Аргумент `amount` ограничен только `min(1) max(64)` (`ItemGiveCommand.java:18`), а `target` — произвольный игрок.
**Причина:** ни родительская команда, ни три подкоманды не вызывают `setPermission`. Это не опора на наследование прав: в этом же коде соседние команды ставят право **и на родителе, и на детях** — `NbtCommand.java:12` + `GetNbtTagsCommand.java:14` + `GetAllNbtListCommand.java:11`, аналогично `MapCommand`/`ExportMapCommand`/`GenerateMapCommand`. `/item` — единственное отступление от этой конвенции.
**Фикс:** добавить `public static final String PERMISSION = "scp.admin.item"` в `ItemCommand`, вызвать `setPermission(PERMISSION)` в конструкторе родителя и во всех трёх подкомандах — ровно как сделано в `NbtCommand`.
**Уверенность:** высокая · прочитаны все четыре класса команд, их регистрация в `SCPModule.registerCommands:181-185` и конвенция соседних команд. Не проверено: не применяет ли `IBukkitCommanderService` собственное правило по умолчанию для команд без права — исходников платформы нет. Если применяет, находка снижается до ⚪.

### S2 🟠 `scp:item-select` выдаёт любой предмет по запросу клиента

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/item/menu/listener/ItemSelectPayloadListener.java:23-26`, `commons-plugin/.../item/menu/ItemSelectMenu.java:22-26`
**Сценарий:** игрок, не открывая никакого меню, шлёт по каналу `scp:item-select` имя предмета → `itemService.getItemStack(name)` → `player.getInventory().addItem(...)`. Работает и в лобби, и на арене: слушатель регистрируется в общем `SCPModule.registerMessageListeners:143`.
**Причина:** серверный `ItemSelectMenu` — это отправитель, а не состояние: `open()` шлёт клиенту список и ничего не запоминает. Сервер не знает, кому и какие `ItemGroup` он показывал, поэтому проверять входящее не с чем.
**Фикс:** хранить на игроке выданный набор (`Map<UUID, Set<ItemGroup>>` с TTL), при обработке проверять, что предмет входит в показанные группы и что сессия меню жива; заодно проверять право, открывшее меню.
**Уверенность:** высокая · прочитаны обе стороны канала и все регистрации. Отдельная от S1 находка: закрытие команд не закрывает этот вектор.

### S3 🟠 `/arena-tp-all` доступна любому игроку

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/arena/command/ArenaTpAllCommand.java:15-18`
**Сценарий:** игрок на арене пишет `/arena-tp-all` → все игроки его арены телепортируются к нему (`:29-31`). Ограничение только `CommandExecutorType.PLAYER`.
**Причина:** `setPermission` не вызван, хотя соседние команды того же модуля (`ScaleCommand:23`, `WalkSpeedCommand:18`, `MapCommand:15`) право ставят.
**Фикс:** `setPermission("scp.admin.arena")` в конструкторе.
**Уверенность:** высокая · прочитан класс целиком и его регистрация в `GameSCPModule.registerCommands:233`.

### S4 🟡 SCP-914 запускается по идентификатору из пакета

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/map/scp914/listener/SCP914StartPayloadListener.java:24-27`, `SCP914SetModePayloadListener`
**Сценарий:** игрок с другого конца карты шлёт `scp:914-start` с `id` структуры → `scp914Manager.prepareMachine(structure)` запускает машину. Проверок дистанции, прав и состояния игрока нет.
**Причина:** обработчик доверяет `id` из payload, а `getStructure(id)` ищет по всем аренам без привязки к отправителю.
**Фикс:** проверять, что структура принадлежит арене отправителя и что игрок в радиусе взаимодействия.
**Уверенность:** высокая для отсутствия проверок в самом слушателе · средняя для последствий: тело `prepareMachine` и `getStructure` прочитаны не построчно, побочные эффекты запуска оценены по названиям.

### S5 ⚪ Карта арены выбирается по строке из метаданных игрока

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/arena/SCPArenaCreator.java:49-57`, `commons-plugin/.../map/SCPMapService.java:85-122`
**Сценарий:** в метаданных игрока приходит `scp.chosenMap` с URL → `read()` скачивает JSON карты. Хост ограничен `tmpfiles.org` (`:94-96`), IP проверяются на приватность (`:98-107`), но содержимое по ссылке подконтрольно тому, кто её загрузил, а `tmpfiles.org` — публичный анонимный хостинг.
**Причина:** значение `chosenMap` — поле профиля игрока (`SCPGamePlayer.java:45`), выставляется командой `/map set` (право есть). То есть путь закрыт правом, и это латентная, а не активная проблема.
**Фикс:** хранить не URL, а идентификатор карты из белого списка; сам список — в конфиге.
**Уверенность:** средняя · цепочка «метаданные → `read`» прочитана целиком; не проверено, может ли `chosenMap` быть установлен иначе, чем командой с правом (поле не персистится, см. D4).

---

## Экономика и предметы

### E1 🔴 Косметика покупается бесплатно, а битое имя остаётся в профиле

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/listener/BuyCosmeticsPayloadListener.java:31-42`
**Сценарий:** игрок шлёт `scp:cms-buy` с любым `itemName` → строка 36 безусловно добавляет его в `gamePlayer.getCosmetics().getPurchased()`, никакой оплаты не происходит: на строке 35 стоит `// TODO: add donate and coins logic`, вызов `donateService.buy()` закомментирован (`:41`). Меню косметики в хотбаре отключено (`LobbySCPModule.java:220-225` закомментирован слот 4), но слушатель зарегистрирован (`LobbySCPModule.java:295`) — эксплуатация не требует UI.
Второй эффект: если имя не существует, `cosmeticsService.equipItem` на строке 37 бросит `IllegalArgumentException` (`commons-plugin/.../cosmetics/CosmeticsService.java:78-80`) — **уже после** того, как мусорная строка попала в `purchased`. Профиль сохраняется с несуществующим предметом.
**Причина:** логика оплаты не написана; порядок операций — «выдать, потом проверить».
**Фикс:** до изменения профиля проверять существование предмета (`getItem(itemName) != null`), затем списывать цену/донат и только при успехе добавлять в `purchased`.
**Уверенность:** высокая · прочитаны слушатель, `CosmeticsService.equipItem`, регистрация слушателя и путь сохранения профиля.

### E2 🔴 Донат-лутбоксы выдают награды без оплаты

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java:114-124`
**Сценарий:** игрок открывает донат-лутбокс (`lootBoxProperties.isDonate() == true`) → метод сразу возвращает `new UnboxLootBoxResponsePayload(rewards)`, награды начисляются. Реальная покупка через `donateService.buy(...)` закомментирована с пометкой `// TODO: Uncomment later` (`:117-124`). Списание монет есть только в ветке `else` — для не-донатных боксов (`:126`).
**Причина:** оплата отключена на время разработки и не восстановлена.
**Фикс:** раскомментировать вызов `donateService.buy` и вернуть проверку `invoiceResult.isSuccess()` перед выдачей; до этого — не выпускать донат-боксы в прод.
**Уверенность:** высокая · прочитан весь метод `unbox`, включая обе ветки и обработку баланса. Отмечу: `DonateService` в лобби — заглушка (`DonateService.java:5-13`, `isDonate` всегда `false`), поэтому **сейчас** ветка `isDonate()` недостижима и находка латентная; она становится активной ровно в момент, когда `DonateService` реализуют. Severity оставлен 🔴, потому что включение доната — очевидный следующий шаг, а дыра при этом не видна.

### E3 🟠 `amount` лутбокса приходит от клиента и не валидируется

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java:94-108`, `UnboxLootBoxPayloadListener.java:25-31`
**Сценарий:** клиент шлёт `scp:cms-l-ubx` с `amount = 1_000_000` → строка 98 создаёт `IntStream.range(0, amount)` и материализует список из миллиона наград (`.toList()`) до всякой проверки цены. При `amount`, отсутствующем в карте цен, `lootBoxProperties.getPriceMap().get(amount)` (`:108`) вернёт `null`, и распаковка в `int` даст NPE.
**Причина:** значение из пакета используется и как размер аллокации, и как ключ карты, без проверки диапазона и принадлежности.
**Фикс:** в начале `unbox` проверять `priceMap.containsKey(amount)` и отвечать ошибкой, если ключа нет; это одновременно ограничивает и размер.
**Уверенность:** высокая · прочитаны слушатель и метод целиком. Не проверено, ограничивает ли транспорт `dev.matswuuu.message` размер входящего JSON — на достижимость NPE это не влияет.

---

## Данные и персистентность

### D1 🔴 Результаты матчей не сохраняются никуда

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/match/MatchService.java:18-26` (тело слушателя закомментировано, `:20-25`), плюс отсутствие `new MatchService(...)` в `LobbySCPModule`
**Сценарий:** матч закончился, `GameMatchService.sendMatchData` отправляет `SaveMatchDataPackage` с киллами, смертями, уроном, ролями и результатом каждого игрока. В лобби этот пакет **никто не принимает**: `MatchService` нигде не создаётся (единственная ссылка — параметр конструктора `SpectateCommand`, который в `LobbySCPModule.registerCommands` не регистрируется), а если бы создавался — тело его слушателя пустое. Данные матча теряются полностью.
Что не накапливается как следствие: `SCPGamePlayer.matches` (история), `roleDataMap` (игры и винрейт по ролям), `StatisticsKey.GAMES/WINS/LOSES/KILLS/DEATHS/DEALT_DAMAGE/RECEIVED_DAMAGE` в `topData`. Собранная на арене статистика (`StatisticsListener.java:22-39`) живёт только до конца матча.
Персистится в итоге лишь `LOBBY_PLAYTIME` — единственный ключ, который пишет `LobbyPlayerService.incrementPlaytime:29`.
**Причина:** подсистема разобрана при уходе от Spring (в комментариях видны `@CachePut`, `Mono`, `Flux`, `matchRepository`) и не собрана обратно на ручной граф.
**Фикс:** восстановить `MatchService` на ручном DI: создать в `LobbySCPModule.registerBeans`, реализовать `save(matchData)` поверх Mongo и вернуть `updatePlayerData` (`:36-58`), где обновляются `matches`, `roleDataMap` и счётчики. До этого — считать любую статистику и лидерборды, кроме лобби-плейтайма, неработающими.
**Уверенность:** высокая · прочитан `MatchService` целиком, проверено отсутствие `new MatchService(` по всему репозиторию, проверены все вызовы `addStatistics` и все места записи `matches`/`roleDataMap`.

### D2 🟠 Приоритет ролей вырожден — все подгруппы получают одинаковый вес

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/role/LobbyRoleService.java:46-89`
**Сценарий:** прямое следствие D1, но с отдельным наблюдаемым эффектом. Так как `matches` всегда пуст, а `roleDataMap` всегда пуст: `roleData` создаётся дефолтным (`:51`), `lastMatchId = -1`, `matches.indexOf(-1) = -1` → `lastIndex = 0` (`:53-54`), `diff = 0 - 0 = 0`, `winrate = 0` (`RoleData.getWinrate:40` возвращает 0 при нуле побед). Итого `priority = 0 + (1 − 0) × 75 = 75` для **каждой** роли, после усреднения по подгруппам — 75 у всех. Сортировка по равным значениям (`:83-89`) даёт порядок обхода `HashBasedTable.cellSet()`, то есть фактически произвольный.
Результат: список предпочтений, уезжающий на арену в `scp.roles`, не отражает ни давность игры на роли, ни винрейт — механизм балансировки ролей не работает.
**Причина:** формула корректна, но её входные данные никогда не заполняются (D1).
**Фикс:** починить D1. Дополнительно стоит вынести `WEIGHT = 75.0` (`:44`) в конфиг и разделить «нет данных» и «винрейт 0»: сейчас новая роль и роль со всеми поражениями неразличимы.
**Уверенность:** высокая · формула и все её входы прочитаны; вывод арифметический.

### D3 🟡 Сохранение профиля падает, если игрок уже оффлайн

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java:37-46`, обработчик ставится на `:69-72`
**Сценарий:** `PlayerDataService` вызывает `cacheUpdateHandler` для игрока, которого уже нет в `Bukkit.getPlayer(...)` или у которого `isOnline() == false` → `serialize` бросает `IllegalStateException("Player not found")` вместо того, чтобы отдать документ. Изменения профиля за сессию не записываются.
**Причина:** сериализация берёт данные не из переданного идентификатора, а из живого `Player#getBungeePlayer()`, то есть жёстко зависит от присутствия игрока в момент записи.
**Фикс:** держать `SCPGamePlayer` в собственной карте по UUID и сериализовать из неё, снимая запись только после подтверждённого сохранения.
**Уверенность:** средняя · сам путь исключения читается однозначно; **не проверено**, в какой момент относительно `PlayerQuitEvent` платформенный `PlayerChangeConnectionStateListener` дергает обработчик — если строго до отключения, окно не открывается. Исходников `ru.cristalix.core.data` нет.

### D4 ⚪ Часть полей профиля не попадает в документ

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/player/persistence/SCPPlayerDocument.java:15-23` против `SCPGamePlayer.java:18-45`
**Сценарий:** `unbanTime`, `chosenRole`, `chosenMap` есть в модели, но отсутствуют в документе, поэтому не переживают перезаход. Для `unbanTime` это значит, что бан очереди действует только до выхода игрока.
**Причина:** маппинг `write`/`read` ручной, поле добавляется в трёх местах.
**Фикс:** если поведение задумано — пометить поля комментарием «сессионные», как уже сделано для `stateMap` (`:47`). Если нет — добавить в документ; для `unbanTime` это, судя по имени, необходимо.
**Уверенность:** высокая для факта отсутствия полей · низкая для того, что это дефект: намерение из кода не следует, `QueueBanServiceImpl` не читался.

---

## Конкурентность

### C1 🟠 Лидерборды обращаются к Bukkit API из async-стадии

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/leaderboard/LeaderboardService.java:139-147` (стадия `thenCompose`) и `:105-119` (`updateSelfLeaderboard`)
**Сценарий:** `updateLeaderboards` запускается **на виртуальном потоке** каждую минуту (`LobbySCPModule.java:158`). Внутри `updateLeaderboard` стадия `.thenCompose(...)` выполняется на потоке, завершившем запрос к Mongo, и там вызывается `Bukkit.getOnlinePlayers()` (`:144`), а дальше `updateSelfLeaderboard` → `Wada.get().getBoardManager().sendSelfContent(...)` (`:114`) — тоже вне главного потока.
**Причина:** к главному потоку возвращается **только** финальная стадия: `.whenCompleteAsync(...)` (`:150`) с исполнителем `MinecraftServer.SERVER::postToMainThread` (`:162`). Промежуточная стадия такого возврата не имеет. То, что автор применил `postToMainThread` в одном месте, показывает: требование известно, а пропуск в другом — недосмотр.
**Фикс:** обернуть перебор онлайна и отправку персональных досок в тот же `postToMainThread`, либо перенести весь блок в финальную стадию.
**Уверенность:** высокая для того, что стадия исполняется вне главного потока (следует из контракта `CompletableFuture` и из явного `Async`-возврата в соседней стадии) · средняя для последствий: реакция diamondpaper на асинхронный `getOnlinePlayers()` не проверена, исходников нет. На ванильном Paper это `AsyncCatcher`-нарушение.

### C2 🟡 Гонка на наборе лидербордов при перезагрузке конфига

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/leaderboard/LeaderboardService.java:27` (`HashSet`), `:39`, `:59`, `:64`, `:170`
**Сценарий:** админ выполняет `/config` (главный поток) → `onReload` вызывает `removeLeaderboards` (`leaderboards.clear()`, `:64`) и `addLeaderboards` (`:59`). Одновременно виртуальный поток итерирует тот же набор в `updateLeaderboards` (`:170`) → `ConcurrentModificationException`, обновление лидербордов падает до следующего тика минуты.
**Причина:** обычный `HashSet` разделён между главным потоком и планировщиком на виртуальных потоках без синхронизации.
**Фикс:** `CopyOnWriteArraySet` (набор маленький, читается часто, пишется редко) либо выполнять перестроение через тот же `executor`.
**Уверенность:** высокая · оба пути и тип коллекции прочитаны; окно узкое, поэтому 🟡.

---

## Баги логики

### B1 🟠 `GameService` не зарегистрирован — матч не завершается по выбиванию

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java:244-265` (22 вызова `registerLifecycle`, `gameService` среди них нет), `game/GameService.java:79-83`
**Сценарий:** игрок погибает → `GameService.preinitialize` никогда не выполнялся, поэтому подписок на `PlayerDeathEvent` нет. Не срабатывает `onPlayerDeathGameMode` (игрок не переводится в `SPECTATOR`, дропы не переносятся, событие смерти не отменяется) и не срабатывает `updateState` (не проверяется условие победы). Матч не заканчивается сам: `endGame` вызывается только из `updateState:246`.
**Причина:** объект создан (`:155`) и роздан зависимостям (`SpectateListener`, `RebornService`, `TimerService`), но сам как `GameLifecycle` не зарегистрирован, хотя интерфейс реализует.
**Фикс:** добавить `lifecycleManager.registerLifecycle(gameService);` рядом с остальными.
**Уверенность:** высокая · перечислены все аргументы `registerLifecycle` в модуле, проверены все вызовы `startGame`/`endGame`/`updateState`.

### B2 🟠 `SCP106Manager` использует `@EventHandler`, не будучи `Listener`

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/role/scp/SCP106Manager.java:44` (`implements GameLifecycle`), `:71-73` (`preinitialize` без подписок), обработчики на `:202`, `:254`, `:269`, `:288`, `:312`
**Сценарий:** игрок бьёт SCP-106 или наступает на его портал — ничего не происходит: пять методов с `@EventHandler` никогда не вызываются. Класс не реализует `org.bukkit.event.Listener`, `pluginManager.registerEvents` для него не вызывается (он идёт только через `registerLifecycle`, `GameSCPModule.java:259`), а `preinitialize` заводит единственную задачу `context.every(20, _ -> damage())`. Работает только периодический урон тем, кто уже в измерении, — но попасть туда нечем.
**Причина:** класс написан в парадигме Bukkit-листенера, а подключён в парадигме арена-скоупного сервиса. Это единственный такой класс на сервере — все остальные используют `context.subscribe(...)`.
**Фикс:** перевести пять обработчиков на `arena.getContext().subscribe(Event.class, this::handler)` в `preinitialize`, сохранив приоритеты (`EventPriority.LOWEST` у двух из них).
**Уверенность:** высокая · проверено по всему репозиторию: `SCP106Manager` — единственный класс с `@EventHandler` без `implements Listener`; перечислены все аргументы `registerEvents`.

### B3 🟠 Двери, лифты и контейнеры не реагируют на клик и не анимируются

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/map/door/DoorService.java:56` (`update()`), `:174` (`onPlayerInteract`), `map/elevator/ElevatorService.java:93`, `:248`, `map/item/container/ContainerService.java:88`
**Сценарий:** игрок кликает по двери с картой доступа — ничего не происходит. `DoorService.onPlayerInteract` ни к чему не подключён: класс не `Listener`, а `context.subscribe(PlayerInteractEvent.class, …)` для него нет (`preinitialize:194-208` только выставляет двери в `CLOSED` и заполняет `doorBlocks`). Даже если бы вызывался, `handleDoor` кладёт структуру в `updatingDoors` (`:152`), а разбирает эту очередь `update()`, у которого **нет ни одного вызывающего** во всём репозитории — анимация не идёт и `scp:upd-door` клиенту не уходит.
То же у `ElevatorService.onPlayerInteract` и `updateElevators()`, и у `ContainerService.onPlayerInteract` (последний вдобавок нигде не создаётся, см. B4).
**Причина:** пропущены подписка и периодическая задача в `preinitialize` — сравни с `game-plugin/.../map/scp914/SCP914Manager.java:316-323`, где сделано и то и другое.
**Фикс:** в `DoorService.preinitialize` добавить `context.every(1, _ -> update())` и `context.subscribe(PlayerInteractEvent.class, this::onPlayerInteract)`; аналогично для `ElevatorService`.
**Уверенность:** высокая · искал вызывающих `update()`/`updateElevators()`/`onPlayerInteract` по всему репозиторию; прочитаны `preinitialize` обоих сервисов.

### B4 🟠 Девять сервисов `game-plugin` не создаются нигде

**Где:** `map/warhead/WarheadService.java`, `map/item/container/ContainerService.java`, `map/item/holder/ItemHolderService.java`, `map/tunnel/TunnelService.java`, `item/consumable/healing/FirstAidManager.java`, `item/tyingdevice/TyingDeviceService.java`, `player/AnimationService.java`, `player/StaminaService.java`, `map/DebugMapService.java`
**Сценарий:** боеголовка не активируется, контейнеры и держатели предметов не работают, туннели не действуют, аптечки и связывание игроков недоступны, серверная стамина не считается. Для каждого класса `grep -rn "new <Class>("` по всему репозиторию даёт ноль попаданий; восемь из девяти реализуют `GameLifecycle` и содержат готовые `preinitialize` с подписками.
Побочно: `MatchData.warheadState` (`GameMatchService.java:47-50`) всегда `DISABLED`, потому что выставить `arena.activatedWarhead` некому.
**Причина:** классы не внесены в `GameSCPModule.registerBeans` при переходе на ручной DI. Ручной граф не даёт ошибки при пропуске регистрации.
**Фикс:** решить по каждому, нужен ли он на этой ветке; нужные — создать в `registerBeans` и зарегистрировать в `LifecycleManager`. Ненужные — удалить, чтобы не создавали ложного впечатления рабочей фичи.
**Уверенность:** высокая · проверено грепом по всему репозиторию для каждого из девяти имён; отделены интерфейсы (`ConditionValidator` — интерфейс, в список не включён) и одноимённый клиентский `StaminaService` из `game-mod`, который как раз зарегистрирован.

### B9 🟠 Мгновенное лечение применяется без списания предмета

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/item/service/consumable/HealingItemService.java:58-88`
**Сценарий:** игрок использует аптечку → строки 61-64 сразу применяют `instant-health-regeneration` и `instant-stamina-regeneration`. Далее, если `usage-duration > 0` и игрок **уже** в состоянии `HEALING`, строка 74 делает `return` — до строки 87, где предмет списывается (`itemStack.setAmount(amount - 1)`). Игрок, спамящий использование во время лечения, получает мгновенное восстановление здоровья и стамины произвольное число раз, не потратив ни одной аптечки.
**Причина:** проверка «уже лечится» стоит после применения эффекта, а списание — в самом конце метода, за всеми ранними выходами.
**Фикс:** перенести все проверки состояния в начало `heal()` (до строки 61) и списывать предмет сразу после них, до применения эффектов.
**Уверенность:** высокая · метод прочитан целиком; путь вызова — `ConsumableListener`, зарегистрированный в `SCPModule.registerEventListeners:129`, то есть достижим.

### B15 🟡 События урона вызываются, но их отмена игнорируется

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java:53-56`
**Сценарий:** плагин или менеджер подписывается на `EntityDamageByEntityEvent` и ставит `setCancelled(true)`, ожидая, что урон не пройдёт. Урон проходит: результат `callEvent()` не проверяется, а следующая строка безусловно применяет повреждение.
**Причина:** события используются как уведомление, а не как средство управления, но их тип (`Cancellable`) обещает обратное.
**Фикс:** проверять `event.isCancelled()` после `callEvent()` и выходить; либо, если отмена намеренно не поддерживается, использовать собственные не-`Cancellable` события, чтобы не вводить в заблуждение.
**Уверенность:** высокая для механики · средняя для последствий: подписчиков, реально пытающихся отменить урон, в этом репозитории я не нашёл (`SCP096Manager` и `SCP173Manager` подписаны на `EntityDamageByEntityEvent`, но их тела построчно не разбирались). Проблема скорее будущая, отсюда 🟡.

### B5 🟡 Первый запрос генерации карты остаётся без ответа

**Где:** `map-loader-plugin/src/main/java/dev/matswuuu/scp/RootSCPMapService.java:63-76`, ответ отправляется только из `copyWorld` (`:96`)
**Сценарий:** арена создаётся с картой, которой ещё нет в кеше миров генератора → ветка `else` (`:66-75`) создаёт мир, строит его из схематиков, сохраняет и выгружает, **не отправляя `LoadGameMapPackage`**. Игровой сервер остаётся в `LoadingState.LOADING_MAP` навсегда: экран загрузки не снимается, `lifecycleManager.onMapLoaded` не вызывается, таймер не стартует (он проверяет `arena.getMap() == null`, `TimerService.java:62`). Только следующий запрос той же карты попадёт в ветку `if` и получит ответ.
**Причина:** отправка ответа реализована лишь на пути копирования уже готового мира.
**Фикс:** после `world.save()` вызвать тот же `copyWorld(arenaId, worldPath, worldName, offset)`, что и в первой ветке.
**Уверенность:** высокая · обе ветки и единственная точка отправки прочитаны; поведение приёмника на игровой стороне (`GameSCPMapService.java:76-87`) тоже прочитано.

### B6 🟡 Клиент шлёт скаляр, сервер ждёт объект

**Где:** `commons-mod/.../item/menu/ItemSelectMenu.java:111` против `commons-plugin/.../item/menu/payload/ItemSelectPayload.java:10`; `commons-mod/.../map/elevator/ElevatorService.java:114` против `commons-game/.../PlayerSelectElevatorFloorPayload.java:11`
**Сценарий:** клиент отправляет `sendJson(SCPChannel.ITEM_SELECT, name)`, где `name` — `String`; сервер десериализует тело в `ItemSelectPayload` с полем `itemName`. У класса нет delegating-конструктора и `@JsonCreator`, поэтому JSON-строка в объект не разворачивается. Аналогично на `scp:elev-select`: клиент шлёт `int`, сервер ждёт `{floor:…}`. Ожидаемый результат — исключение десериализации, то есть выбор предмета и выбор этажа не работают.
**Причина:** формы payload разошлись между сторонами; общего типа для этих двух каналов нет.
**Фикс:** отправлять с клиента объект (`new ItemSelectPayload(name)`, `new PlayerSelectElevatorFloorPayload(floorIndex)`), вынеся оба класса в общий модуль.
**Уверенность:** средняя · обе стороны прочитаны, конструкторов-делегатов нет; **не проверено**, не разворачивает ли скаляр сам транспорт `dev.matswuuu.message` (исходников нет). Если разворачивает — находка отпадает. Косвенный аргумент за: соседние каналы шлют именно объекты.

### B14 🟡 NPE при входе на арену без метаданных

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/player/listener/PlayerJoinArenaDataEventListener.java:60-72`, `:129`
**Сценарий:** игрок попадает на арену не через очередь (прямой трансфер, реконнект, тест) → `arena.getPlayerMetadata()` не содержит его UUID, и строка 129 подставляет пустой `JsonObject`. В `setRole` ветка `chosenRole == null` безусловно делает `playerMetadata.get(MetadataKey.ROLES).getAsString()` (`:63-64`) → `NullPointerException` в обработчике входа, игрок остаётся без роли и без косметики.
**Причина:** отсутствие ключа не отличается от «роль не выбрана».
**Фикс:** проверять `jsonRoles == null` и в этом случае ставить пустой список доступных ролей (тогда сработает штатный лог `Could not assign any role` в `GameRoleService:147`) либо роль по умолчанию.
**Уверенность:** высокая · путь прочитан целиком, включая источник метаданных на стороне лобби (`QueueEventListener.onJoinQueue:76-93`, где `scp.roles` ставится только при `chosenRole == null`).

### B7 🟡 `CosmeticsParticleService` в моде никогда не инициализируется

**Где:** `commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java:68-75` (регистрация бинов), сам класс — `commons-mod/.../cosmetics/particle/CosmeticsParticleService.java:36`
**Сценарий:** сервер шлёт `scp:cms-part-add` / `scp:cms-part-rem`, клиент их не обрабатывает — партиклы косметики не появляются. Класс реализует `Bean` и подписывается на оба канала в `init()` (`:62`, `:70`), но `registerBean` для него не вызывается ни в `SCPMod.registerBeans`, ни в `GameSCPMod`, ни в `LobbySCPMod`, поэтому `init()` не выполняется. Импорт в `SCPMod.java:4` присутствует — намерение было.
**Причина:** пропущена строка регистрации.
**Фикс:** добавить `registerBean(new CosmeticsParticleService());` в `SCPMod.registerBeans()`.
**Уверенность:** высокая · проверены все `registerBean` в трёх модах и все ссылки на класс.

### B8 🟡 `currentStructure` всегда `null`, прогресс достижения зон не растёт

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/map/GameSCPMapService.java:90-106`
**Сценарий:** метод `updatePlayerStructures()` помечен `// TODO: Run periodically using Arena#getContext` и **не вызывается ниоткуда**. Из-за этого `SCPSessionPlayer.currentStructure` никогда не выставляется, а `RebornService.increaseOfficeReachPercent` / `increaseStreetReachPercent` (`:265`, `:280`) не вызываются — механика прогресса по зонам `office`/`street` не работает. Единственное чтение `currentStructure` — в `WarheadService.java:62`, который сам не создаётся (B4).
**Причина:** периодический вызов не реализован.
**Фикс:** зарегистрировать `context.every(…, _ -> updatePlayerStructures())` — но метод обходит **все** активные арены, поэтому при переносе в арена-скоупный контекст его надо сузить до одной арены, иначе работа будет дублироваться на каждую.
**Уверенность:** высокая · проверено отсутствие вызывающих и все чтения `currentStructure`.

---

## Латентное и на будущее

### B10 ⚪ Версия матча — строковый литерал `"null"`

**Где:** `game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java:149-154`, поле используется в `match/GameMatchService.java:59`
**Сценарий:** в `MatchData.version` записывается текст `null`, а не отсутствие значения. В аналитике по сохранённым матчам это даёт группу с именем `null`, неотличимую при беглом взгляде от пустого поля, но ведущую себя как обычная строка.
**Причина:** заглушка передана как строка вместо `null` или реальной версии.
**Фикс:** передавать `getClass().getPackage().getImplementationVersion()` или версию проекта из ресурса; на время разработки — `null`, а не `"null"`.
**Уверенность:** высокая · путь значения прослежен от конструктора до `MatchData`. Активность сейчас нулевая: матчи всё равно не сохраняются (D1), отсюда ⚪.

### B11 ⚪ Проверка уникальности NBT-ключей не работает, дубль уже есть

**Где:** `commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java:95-99`, дубликат — `:50` и `:66`
**Сценарий:** `registerNbt` защищается от дублей через `assert`, а `docker/plugin/jvm.options` не содержит `-ea` — утверждение выброшено, проверки нет. Ключ `max-damage` уже объявлен дважды: `SHOTGUN_MAX_DAMAGE` и `FRAG_GRENADE_MAX_DAMAGE`. Сегодня это безвредно (дробовик и граната — разные предметы, теги не встречаются на одном стеке), но следующий дубликат на одном предмете пройдёт так же молча и приведёт к перезаписи значения.
**Причина:** `assert` вместо исключения. В соседнем `SCPChannel.registerChannel:94-99` та же проверка сделана через `IllegalArgumentException` и работает.
**Фикс:** заменить `assert` на бросок исключения, как в `SCPChannel`; развести `max-damage` на два ключа.
**Уверенность:** высокая · дубликат найден программно, отсутствие `-ea` проверено в `jvm.options`.

### B16 ⚪ `/config` глотает исключение без записи в лог

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/config/command/ReloadConfigCommand.java:24-26`
**Сценарий:** админ правит конфиг и делает `/config`; при ошибке разбора он видит `Unexpected error occurred during config reloading`, а причина не попадает ни в лог, ни в сообщение. Диагностировать опечатку в JSON нечем.
**Причина:** `catch (Exception e)` без `log.error`.
**Фикс:** логировать исключение и добавить в сообщение `e.getMessage()`.
**Уверенность:** высокая.

### B12 ⚪ Серверный `RoleData.getTotalGames()` считает ключи, а не игры

**Где:** `lobby-plugin/src/main/java/dev/matswuuu/scp/player/data/RoleData.java:17-19`
**Сценарий:** метод возвращает `games.size()` — количество различных значений `MatchResult` в карте, максимум 4, вместо суммы игр. Сегодня **не вызывается**: единственный вызывающий `getTotalGames()` в репозитории — `lobby-mod/.../admin/AdminMenu.java:223`, но он работает с другим классом, `commons-lobby/.../admin/RoleData.java:17-19`, где та же операция реализована **правильно** (`wins + loses + draws + quits`).
**Причина:** одноимённые классы в разных модулях разошлись реализациями.
**Фикс:** исправить на `games.values().stream().mapToInt(Integer::intValue).sum()` до того, как метод кому-то понадобится.
**Уверенность:** высокая · проверены оба класса и все вызовы; именно из-за двух одноимённых `RoleData` находка снижена с 🟠 до ⚪.

### B13 ⚪ `StateMap.containsValue` бросает `ClassCastException`

**Где:** `commons-plugin/src/main/java/dev/matswuuu/scp/player/StateMap.java:44-48`
**Сценарий:** метод переопределён так, что приводит **значение** к `PlayerState`: `removeExpired((PlayerState) value)`. Значения в карте — `Long`, поэтому любой вызов `containsValue(someLong)` даст `ClassCastException`. Сейчас метод нигде не вызывается.
**Причина:** копипаста из `containsKey`, где приведение корректно.
**Фикс:** удалить переопределение — для карты «состояние → время истечения» поиск по значению смысла не имеет.
**Уверенность:** высокая · проверены все вызовы `containsValue` в репозитории.

---

## Системные наблюдения

Отдельные находки выше в основном — проявления четырёх системных причин. Чинить стоит их.

**1. Ручной DI не сигнализирует о пропуске регистрации.** После ухода от Spring граф собирается вручную в `SCPModule`/`GameSCPModule`/`LobbySCPModule`, и забытый `registerBean`/`registerLifecycle`/`context.subscribe` не даёт ни ошибки компиляции, ни предупреждения в рантайме — фича просто молчит. Отсюда B1, B2, B3, B4, B7, B8 и половина D1. Лечится не поштучно: стоит завести проверку на старте — например, `SCPModule.init()` в конце сверяет, что каждый созданный `GameLifecycle` попал в `LifecycleManager`, и пишет `log.warn` о тех, кто не попал. Дешёвая страховка, которая закрыла бы шесть находок сразу.

**2. Граница доверия отсутствует как слой.** Из 13 каналов клиент→сервер серверную проверку делает ровно один (`PlayerSelectElevatorFloorPayloadListener` смотрит, в лифте ли игрок). Остальные принимают payload как истину: S2, S4, E1, E3. Причина в том, что сервер не хранит состояния UI — меню отправляется и забывается. Полезнее не латать каждый слушатель, а ввести общий механизм: серверная сессия открытого меню с TTL и проверка «этот игрок сейчас вправе прислать это сообщение» в базовом классе `PayloadListener`.

**3. Оплата и учёт отключены на время разработки и не восстановлены.** `// TODO: add donate and coins logic`, `// TODO: Uncomment later`, полностью закомментированный `MatchService`, заглушка `DonateService` (`isDonate` всегда `false`, `getDiscount` всегда 0), закомментированный `statisticService.addStatistics` в `LobbyPlayerService:37`. Это E1, E2, D1, D2. Опасность в том, что отключение невидимо снаружи: код выглядит рабочим и вызывается штатно. Стоит либо закрыть эти пути явным `throw new UnsupportedOperationException`, либо повесить `log.warn` на старте, чтобы «экономика выключена» было видно в логе прода.

**4. Одинаковые полные имена классов маскируют расхождения.** 36 пар классов носят одно FQN в разных модулях. Это уже привело к разошедшимся реализациям (`RoleData` — B12; `SCP914SetModePayload` в `commons-game` и `commons-mod` различаются наличием `getMode()`) и делает любой поиск по имени двусмысленным. При ревью и правках проверять модуль, а не имя; при добавлении нового payload не заводить одноимённый класс на клиенте.

Отдельно стоит отметить обратное — **что сделано аккуратно**: `SCPChannel` защищает уникальность каналов исключением; `GrenadeService.explode` корректно удаляет только сработавшие гранаты (в отличие от паттерна, который легко было бы скопировать неверно); `SCPMapService.read` содержит явную SSRF-защиту с проверкой адресов; `LeaderboardService` знает про главный поток и применяет `postToMainThread` — пропуск в C1 тем и заметен, что рядом сделано правильно.
