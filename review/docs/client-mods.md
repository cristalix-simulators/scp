# Клиентские моды: `commons-mod`, `game-mod`, `lobby-mod`

**Кратко:** клиентская часть — моды под Cristalix **EngineX**, собираемые Gradle-плагином `gg.cristalix.bundler` в обфусцированный бандл. Java **8**. Каркас — `SCPMod extends JavaMod` ([`SCPMod.java:32`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)) со своим мини-DI на интерфейсе `Bean` ([`Bean.java:3`](../commons-mod/src/main/java/dev/matswuuu/scp/Bean.java)). Мод отвечает за весь интерфейс и визуал: HUD, меню, 3D-объекты карты, партиклы, подсветку.

## Три модуля

| Модуль | Файлов | Главный класс | Артефакт |
|---|---|---|---|
| `commons-mod` | 33 | `SCPMod` (абстрактный каркас) | библиотека |
| `game-mod` | 18 | `GameSCPMod` ([`GameSCPMod.java:12`](../game-mod/src/main/java/dev/matswuuu/scp/GameSCPMod.java)) | `game-server/mods/mod.jar` |
| `lobby-mod` | 54 | `LobbySCPMod` ([`LobbySCPMod.java:8`](../lobby-mod/src/main/java/dev/matswuuu/scp/LobbySCPMod.java)) | `lobby-server/mods/mod.jar` |

Зависимости: `commons-mod` → `commons` + `cosmetics-data` (api) + `commons-game` (implementation); `game-mod` → `commons-mod` + `commons-game`; `lobby-mod` → `commons-mod` + `commons-lobby`. Плюс `gg.cristalix:enginex:5.16.5`, `gg.cristalix:particle-system:2.2.1`, `dev.matswuuu.message:mod`.

## Жизненный цикл мода

```
onLoad()            SCPMod.java:96      INSTANCE = this; onDisable += destroyBeans; registerBinds()
asyncOnLoad()       SCPMod.java:103     registerBeans() → initBeans() → init()
                                        ModTransfer("scp-mod").send("scp:mod-loaded")   ← рукопожатие с сервером
```

`registerBean(T)` кладёт бин в `Map<Class<?>, Bean>` ([`:46-49`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)), `getBean(Class<T>)` достаёт. `initBeans()` обходит `beans.values()` — **порядок не определён** (`HashMap`).

Базовые бины `SCPMod.registerBeans()` ([`:68-75`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)): `GlowService`, `PlayerManager`, `GunService`, `GunHudService`, `DoorService`, `HideService`.

| Мод | Добавляет бинов | Добавляет в `init()` |
|---|---|---|
| `GameSCPMod` | `HudService`, `GameTimerService(hudService)`, `TabService`, `StaminaService`, `ItemHolderService`, `MapConfigService`, `SCP914Manager` | `MapItemMenu.init()` |
| `LobbySCPMod` | `CosmeticsService` | `AdminMenu.init()`, `InventoryMenu.init()` |

`SCPMod.init()` ([`:90-93`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)) вызывает статические `ItemSelectMenu.init()` и `CamouflageRoleSelectionMenu.init()` — часть меню инициализируется **статически**, а не через бины.

**Разрыв: `CosmeticsParticleService` не зарегистрирован.** Класс существует ([`commons-mod/.../cosmetics/particle/CosmeticsParticleService.java:36`](../commons-mod/src/main/java/dev/matswuuu/scp/cosmetics/particle/CosmeticsParticleService.java), реализует `Bean`) и импортирован в `SCPMod` ([`SCPMod.java:4`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)), но `registerBean` для него не вызывается ни в каркасе, ни в наследниках. Значит его `init()` не выполняется, и две подписки `MessageService.registerListener` на строках 62 и 70 не создаются — партиклы косметики (`scp:cms-part-add` / `scp:cms-part-rem`) на клиенте не обрабатываются.

## Бинды

`registerBinds()` ([`SCPMod.java:77-88`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)) создаёт два статических бинда с **пустыми обработчиками** (`() -> {}`):

| Бинд | Клавиша по умолчанию | Действие |
|---|---|---|
| `RELOAD_GUN_BINDING` | `R` | — (пусто) |
| `MICRO_HID_STOP_BINDING` | `G` | — (пусто) |

Реальные отправки `scp:gun-recharge` и `scp:mh-stop` делает `GunService` мода ([`GunService.java:116,:128`](../commons-mod/src/main/java/dev/matswuuu/scp/item/weapon/gun/GunService.java)) — бинды здесь нужны только чтобы клавиши появились в настройках и их подпись можно было показать в HUD.

`KeyBind` ([`KeyBind.java:14`](../commons-mod/src/main/java/dev/matswuuu/scp/util/KeyBind.java)) — обёртка над `KeyBinding` EngineX:
- идентификация биндов идёт **по строке описания** (`description.equals(event.getName())`, [`:45`](../commons-mod/src/main/java/dev/matswuuu/scp/util/KeyBind.java)), и повторная регистрация с тем же описанием пропускается ([`:38-41`](../commons-mod/src/main/java/dev/matswuuu/scp/util/KeyBind.java));
- встроенный антидребезг **200 мс** (`COOLDOWN`, [`:16,:74-79`](../commons-mod/src/main/java/dev/matswuuu/scp/util/KeyBind.java));
- `bindText`/`updateText` перерисовывают подпись клавиши каждый `PreTickEvent` — то есть текст всегда актуален, но и пересчитывается каждый тик.

Третий бинд (меню предметов карты, клавиша `H` = код 35) объявлен **на сервере** и уезжает клиенту через Wada: `gameService.addKeyBinding(...)` ([`GameSCPModule.java:219-226`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)).

## Что мод делает

| Область | Классы (мод) | Соответствие на сервере |
|---|---|---|
| двери, лифты | `map/door/DoorService`, `map/door/DoorBanner`, `map/elevator/{ElevatorService,Elevator,ElevatorFloor}` | `game-plugin/.../map/door`, `.../map/elevator` |
| фейковые блоки и 3D | `map/FakeBlock3dRender`, `map/WorldButton`, `map/WorldObject` | — |
| оружие | `item/weapon/gun/{GunService,ShotBullet}`, `hud/GunHudService` | `commons-plugin/.../item/service/weapon/gun` |
| меню предметов | `item/menu/ItemSelectMenu`, `game-mod/.../map/item/MapItemMenu` | `ItemSelectMenu` (сервер) |
| камуфляж | `item/camouflage/CamouflageRoleSelectionMenu` | `CamouflageManager` |
| подсветка, скрытие | `glow/GlowService`, `hide/HideService` | `SCP939Manager` (glow) |
| HUD | `game-mod/.../hud/{HudService,tab/TabService,timer/GameTimerService}`, элементы `StatsContainer`, `UsingItemElement` | `GameService`, `TimerService` |
| SCP-914 | `game-mod/.../map/scp914/{SCP914Manager,SCP914Structure,menu/SCP914RecipeMenu,element/SCP914StructureControlElement}` | `SCP914Manager` |
| косметика | `lobby-mod/.../cosmetics/**` (меню, фильтры, превью на каждый тип) | `CosmeticsService` |
| лутбоксы | `lobby-mod/.../cosmetics/lootbox/**` **и** `lobby-mod/.../simulator/**` | `LootBoxService`, `CosmeticsLootBoxMenu` |
| админка, матчи | `lobby-mod/.../admin/AdminMenu`, `lobby-mod/.../match/**` | `AdminService`, `MatchService` |
| стамина | `game-mod/.../player/StaminaService` | серверный `StaminaService` **не подключён** |

**Два параллельных набора лутбоксов в `lobby-mod`:** `dev.matswuuu.scp.cosmetics.lootbox.*` (`CosmeticsLootBoxMenu`, `LootBoxManager`, `RewardElement`) и `dev.matswuuu.simulator.*` (`LootBox`, `LootBoxMenu`, `LootBoxData`, `LootBoxSettings`, `LootBoxReward`, `RollSpeed`, `element/*`, `event/LootBoxBanItemEvent`, `util/RandomUtils` — 16 файлов). Второй набор в пакете `simulator` — из другого проекта; какой из них живой, надо смотреть по вызовам из `LobbySCPMod` (зарегистрирован только `CosmeticsService`, а меню инициализируются статически).

## Одинаковые имена классов на клиенте и сервере

36 пар классов имеют **совпадающее полное имя** в разных модулях — клиентская и серверная реализации одной сущности. Например `dev.matswuuu.scp.map.door.DoorService` есть и в `commons-mod`, и в `game-plugin`. Полный разбор, включая три пары, реально конфликтующие на одном classpath, — в [`protocol.md`](protocol.md).

Практический вывод для работы в модах: открывая файл по имени класса, всегда проверяй, из какого модуля он взят. Признак клиентской стороны — импорты `gg.cristalix.enginex.*`, `dev.xdark.clientapi.*`, `org.lwjgl.*`, `lombok.val`.

## Ресурсы: `src/main/codegen/resources.json`

В каждом моде есть `src/main/codegen/resources.json`: `commons-mod` — пустой массив, `game-mod` — 120 записей, `lobby-mod` — 157. Формат:

```json
{ "class": "dev.matswuuu.sprukkit.mod.resource.texture.TextureResource",
  "location": "captain",
  "url": "https://storage.c7x.dev/matswuuu/scp/v0.0.1/resources/textures/skin/captain.png" }
```

Все 277 URL ведут на `storage.c7x.dev` — текстуры скинов и звуки лежат вне репозитория и версионированы путём `v0.0.1`.

**Эти файлы сейчас ничем не используются.** Поле `class` ссылается на `dev.matswuuu.sprukkit.mod.resource.*` — фреймворк sprukkit из проекта удалён (`grep dev.matswuuu.sprukkit` по `.java` даёт 0 попаданий, зависимости нет ни в одном `build.gradle.kts`). Слово `codegen` не встречается ни в одном скрипте сборки. То есть это вход для генератора, которого больше нет; ссылки на ресурсы в коде мода по этим `location` не ищутся.

## Сборка мода

`gg.cristalix.bundler` 6.1.4, блок `bundle {}` в `game-mod/build.gradle.kts` и `lobby-mod/build.gradle.kts`:

| Параметр | `game-mod` | `lobby-mod` |
|---|---|---|
| `modName` | `SCP` | `SCP Lobby` |
| `mainClass` | `dev.matswuuu.scp.GameSCPMod` | `dev.matswuuu.scp.LobbySCPMod` |
| `asyncModLoad` | `true` | `true` |
| `optimizationPasses` | **0** | **0** |

`asyncModLoad = true` — поэтому основная работа в `asyncOnLoad()`, а не в `onLoad()`.

Бандлер прогоняет ProGuard, и `afterEvaluate` добавляет обязательные исключения:

```kotlin
keepclassmembernames("class ** { <fields>; }")   // имена полей нужны для JSON-сериализации payload
keepclassmembers("class * { synthetic <methods>; }")
keepclasseswithmembers("class * { synthetic <methods>; }")   // "Fixes throw null"
```

Смысл: имена полей сохраняются, потому что payload сериализуются по именам полей — обфускация полей сломала бы протокол с сервером. Синтетические методы (лямбды) сохраняются от бага «throw null». `optimizationPasses = 0` отключает оптимизации ProGuard.

`compileJava { dependsOn("clean") }` — сборка мода всегда полная. `jar { duplicatesStrategy = EXCLUDE }` маскирует дубли классов (см. [`protocol.md`](protocol.md)).

Отчёты ProGuard пишутся в `build/`: `usage.txt`, `mapping.txt`, `proguard-configuration.txt`.

## Связи

- Каналы, payload, рукопожатие `scp:mod-loaded` — [`protocol.md`](protocol.md)
- Ресурс-пак (текстуры предметов, CIT) и деплой мода — [`build-deploy.md`](build-deploy.md)
- Серверные аналоги сервисов — [`items.md`](items.md), [`map.md`](map.md)
