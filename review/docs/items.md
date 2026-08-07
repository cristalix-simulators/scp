# Предметы: конфиг → NBT → поведение

**Кратко:** предмет описывается в конфиге (`scp.item`), превращается в `ItemStack` с набором NBT-тегов, а вся дальнейшая логика читает **только NBT**, а не конфиг. Точка входа — `ItemService.getItemStack(String)` ([`ItemService.java:31`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/ItemService.java)). Подсистема живёт целиком в `commons-plugin/.../item/` (~60 файлов) и потому доступна и лобби, и игре, и генератору карт.

## Три слоя

| Слой | Пакет | Роль |
|---|---|---|
| `config/` | `item/config/**` | POJO-определения: что за предмет и с какими параметрами (14 подтипов) |
| `provider/` | `item/provider/**` | превращение определения в материал + NBT + лор (14 провайдеров) |
| `service/`, `listener/` | `item/service/**`, `item/listener/**` | поведение: стрельба, гранаты, лечение, SCP-предметы |

Ключевое свойство: **после создания `ItemStack` определение больше не нужно.** Все параметры (урон, кулдаун, ёмкость магазина, радиус) записаны в NBT самого предмета. Значит предмет, выданный до правки конфига, сохраняет старые параметры навсегда, а `/config` их не обновит.

## Конфиг: полиморфизм по полю `type`

`ItemConfig` ([`ItemConfig.java:10`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/config/ItemConfig.java)) хранит `Collection<ItemDefinition>` и отдаёт его как `Map<name → definition>` ([`:15-18`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/config/ItemConfig.java)).

`ItemDefinition` ([`ItemDefinition.java:23-39`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/config/ItemDefinition.java)) — абстрактный класс с `@JsonTypeInfo(use = Id.NAME, property = "type")` и 14 подтипами. **Аннотации — Jackson 2 (`com.fasterxml.jackson.annotation`)**, хотя мапперы — Jackson 3; введение типа читается интроспектором Jackson 3.

Дискриминаторы `type` (строка в JSON → класс):

| `type` | Класс определения | Провайдер |
|---|---|---|
| `camouflage` | `CamouflageItemDefinition` | `CamouflageItemNbtProvider` |
| `card` | `CardItemDefinition` | `CardItemNbtProvider` |
| `healing` | `HealingItemDefinition` | `HealingItemNbtProvider` |
| `bullet` | `BulletDefinition` | `BulletItemNbtProvider` |
| `tying-device` | `TyingDeviceDefinition` | `TyingDeviceNbtProvider` |
| `scp-207` / `scp-268` / `scp-428-v` | `SCP207/268/428VItemDefinition` | одноимённые провайдеры |
| `gun` / `shotgun` / `micro-hid` / `mgfr0` | `GunDefinition`, `ShotgunDefinition`, `MicroHIDDefinition`, `MGFR0Definition` | `GunNbtProvider`, `ShotgunNbtProvider`, `MicroHidNbtProvider`, `MGFR0NbtProvider` |
| `frag-grenade` / `flash-grenade` | `FragGrenadeDefinition`, `FlashGrenadeDefinition` | `FragGrenadeNbtProvider`, `FlashGrenadeNbtProvider` |

Иерархия определений — **сиблинги, а не цепочка**: четыре вида оружия наследуют `AbstractGunDefinition`, две гранаты — `GrenadeDefinition`, `HealingItemDefinition` — `ConsumableItemDefinition`. Абстрактные `AbstractGunDefinition`, `GrenadeDefinition`, `ConsumableItemDefinition` в `@JsonSubTypes` не перечислены и в конфиге напрямую не встречаются.

Файлы: `commons-plugin/src/main/resources/config/scp/item/**` — `camouflage.json`, `card.json`, `tying-device.json`, `consumable/healing.json`, `scp/scp-207.json`, `scp/scp-268.json`, `scp/scp-428-V.json`, `weapon/bullet.json`, `weapon/grenade.json`, `weapon/gun.json`. Все собираются в один ключ `scp.item` (см. [`configuration.md`](configuration.md)).

## Провайдеры и выбор по `match`

`ItemNbtProvider<T>` ([`ItemNbtProvider.java:15`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/provider/ItemNbtProvider.java)) даёт:

| Метод | Дефолт | Что переопределяют |
|---|---|---|
| `match(ItemDefinition)` | абстрактный | всегда `instanceof <свой тип>` |
| `getMaterial(T)` | `Material.CLAY_BALL` ([`:30`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/provider/ItemNbtProvider.java)) | редко |
| `getTexture(T)` | `itemDefinition.getName()` ([`:44`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/provider/ItemNbtProvider.java)) | — |
| `getLocalizedName(T)` | `localizedName` из конфига, иначе `I18nPattern.ITEM_LOCALIZED_NAME` от имени | — |
| `getNbt(T)` | базовые 3 тега | каждый провайдер добавляет свои |
| `getLore(T)` | абстрактный | каждый |

Базовые теги, которые есть у **любого** предмета ([`ItemNbtProvider.java:47-53`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/provider/ItemNbtProvider.java)):

| Тег | Тип | Смысл |
|---|---|---|
| `game-item` | byte 1 | признак «наш предмет» (`SCPNBT.GAME`) |
| `name` | string | идентификатор определения (`SCPNBT.NAME`) |
| `can-be-dropped` | byte 0/1 | можно ли выбросить |
| `scp` | string | ключ текстуры (`SCPNBT.TEXTURE_KEY`), ставится в `getNbtTag` ([`:58`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/provider/ItemNbtProvider.java)) |

Тег `scp` — тот же ключ, по которому ресурс-пак подменяет модель: сборочная задача `bundleResourcePack` пишет CIT-проперти с `nbt.scp=<имя>` ([`build.gradle.kts:33-46`](../build.gradle.kts)). То есть **`getTexture()` обязан вернуть имя, под которым текстура лежит в ресурс-паке**, иначе предмет отрисуется как `CLAY_BALL`.

**Ограничение, которое надо соблюдать при добавлении провайдера.** `nbtProviders` — `HashSet` ([`ItemService.java:16`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/ItemService.java)), а выбор — `filter(match).findFirst()` ([`:33-36`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/ItemService.java)). Порядок обхода `HashSet` не определён, поэтому если два провайдера сматчат одно определение, выбор будет непредсказуемым. Сейчас пересечений нет ровно потому, что иерархия определений — сиблинги. Провайдер, чей `match` ловит суперкласс, эту гарантию сломает.

Регистрация 14 провайдеров — `SCPModule.registerItemServices()` ([`SCPModule.java:148-161`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)).

## Сборка `ItemStack`

`ItemService.getItemStack` ([`:31-52`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/ItemService.java)):

1. определение по имени из конфига;
2. первый подходящий провайдер, иначе `IllegalArgumentException("Item %s not found")`;
3. `ItemStack` с материалом от провайдера, `amount = 1` — **всегда 1**, `maxAmount` из определения здесь не используется;
4. NBT ставится через NMS: `CraftItemStack.asNMSCopy` → `setTag` → `asBukkitCopy`;
5. `localizedName` и лор — через `ItemMeta`.

`getItemGroups(Collection<ItemGroup>)` ([`:54-65`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/ItemService.java)) собирает предметы по группам `ItemGroup` (`CARD`, `BULLET`, `GUN`, `GRENADE`, `CONSUMABLE`, `OTHER` — [`ItemGroup.java:3`](../commons/src/main/java/dev/matswuuu/scp/item/ItemGroup.java)) для меню выбора.

## `SCPNBT` — реестр ключей

`commons/.../item/SCPNBT.java` — 64 вызова `registerNbt`, ключи разделяются с клиентом (модуль `commons`, Java 8).

**Проверка уникальности не работает.** `registerNbt` ([`SCPNBT.java:95-99`](../commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java)) использует `assert`, а `docker/plugin/jvm.options` не содержит `-ea` — утверждение выкинуто из байткода на этапе загрузки класса. Дубликат в коде уже есть: **`max-damage`** объявлен дважды — `SHOTGUN_MAX_DAMAGE` ([`:50`](../commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java)) и `FRAG_GRENADE_MAX_DAMAGE` ([`:66`](../commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java)). На поведение это сейчас не влияет (дробовик и граната — разные предметы), но новый дубликат так же пройдёт молча. Сравни с `SCPChannel.registerChannel`, где та же проверка сделана исключением и работает.

Три ключа `mg-fr-0-<class>-damage` собираются из `GameClass` ([`SCPNBT.java:51-53`](../commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java)) — то есть MG-FR-0 бьёт по-разному за `mtf` / `chaos` / `scp`.

Последние три ключа помечены комментарием `// Metadata` ([`SCPNBT.java:89-93`](../commons/src/main/java/dev/matswuuu/scp/item/SCPNBT.java)) — `camouflage-role`, `scp-914-player`, `tied-player-owner` — это ключи метаданных **игрока**, а не предмета, хотя лежат в том же реестре.

## `NBTUtils`: сеттеры возвращают новый `ItemStack`

`commons-plugin/.../util/NBTUtils.java` — обёртка над NMS-тегами для `ItemStack` и `Entity`.

**Главная ловушка:** для `ItemStack` сеттеры (`setInt`, `setLong`, `setString`, `setUUID`, …) **возвращают новый `ItemStack`** ([`NBTUtils.java:25-30`](../commons-plugin/src/main/java/dev/matswuuu/scp/util/NBTUtils.java) — `setNbtTag` делает `asBukkitCopy`). Игнорировать возвращаемое значение нельзя. Правильный паттерн — как в `GunService`:

```java
gun = NBTUtils.setInt(gun, SCPNBT.GUN_BULLETS, bullets - 1);
player.getInventory().setItemInMainHand(gun);          // GunService.java:123-124
```

Для `Entity` те же методы **`void`** и пишут в `datawatcher` (`Entity.CUSTOM_NBT`, [`NBTUtils.java:32-36`](../commons-plugin/src/main/java/dev/matswuuu/scp/util/NBTUtils.java)) — то есть NBT сущности **синхронизируется клиенту**.

UUID хранится двумя ключами `<key>Most` / `<key>Least`; поэтому `hasKey` проверяет и `hasKey`, и `hasUUID`, а `removeKey` удаляет обе половины ([`NBTUtils.java:38-58`](../commons-plugin/src/main/java/dev/matswuuu/scp/util/NBTUtils.java)).

## Оружие

`GunService` ([`GunService.java:37`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)), тикается каждые 2 тика из `SCPModule` ([`SCPModule.java:174`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)).

**Пули не летят.** `tick()` ([`:58-102`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)) прогоняет весь путь пули в одном цикле `while` — шагами по `direction.length()/10` до первого непроходимого блока или до `max-distance` — и в `finally` **очищает `shotBullets` целиком** ([`:99-101`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)). То есть выстрел — мгновенный рейкаст, а не снаряд; коллекция живёт один тик.

Проходимость блока — `canPass` ([`:50-56`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)): не-solid **и id < 3000**, либо id в `Constant.BULLET_IGNORE` ([`Constant.java:26`](../commons/src/main/java/dev/matswuuu/scp/util/Constant.java)). Порог 3000 отделяет ванильные блоки от кастомных Cristalix.

Стрельба: `shoot` ([`:144`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)) отбивается кулдауном `CooldownUtils.execute(player, "gun-shoot", …)`; `instantShoot` ([`:114`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)) списывает патрон, ставит `PlayerState.SHOT_RECENTLY` на 3 секунды и рассылает `scp:gun-shoot` **всем игрокам мира** ([`:138-141`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)).

Перезарядка `rechargeGun` ([`:172-224`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)) блокируется состояниями `HEALING`, `FLASHED`, `GUN_RECHARGING` ([`:39-43`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)), ставит `GUN_RECHARGING` и `SLOT_FOCUSED` до `end`, и досыпает патроны отложенной задачей через `rechargeDuration / 50` тиков. Патроны — отдельные предметы типа `bullet` с совпадающим `name` ([`isBulletMatch`, `:154-158`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/GunService.java)).

**MicroHID** — конечный автомат `PREPARING → SHOOTING → STOPPING` (+`FORCE_STOPPING`), `MicroHIDManager` ([`MicroHIDManager.java:21`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/MicroHIDManager.java)), тик каждые 2 тика. В фазе `SHOOTING` каждый тик зовётся `gunService.shoot` ([`:46`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/MicroHIDManager.java)). Досрочная остановка (`scp:mh-stop` от клиента) **безвозвратно уменьшает урон самого предмета** на `mh-damage-reduction` ([`:91-95`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/weapon/gun/MicroHIDManager.java)) — предмет деградирует от использования.

## Расходники и лечение

`HealingItemService` ([`HealingItemService.java:25`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/consumable/HealingItemService.java)), тик каждые 20 тиков.

Модель двухфазная: мгновенная часть (`instant-health-regeneration`, `instant-stamina-regeneration`) применяется сразу в `heal()`, а растянутая (`health-regeneration`, `stamina-regeneration`) — через `ConsumingItem` в наборе `items`, который перебирается в `activate()` ([`:43-48`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/consumable/HealingItemService.java)) до `removeTime`.

`healing-remove-effects` — список строк-имён `PlayerState`, которые снимаются при использовании ([`:66-68`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/consumable/HealingItemService.java)); значение парсится через `PlayerState.valueOf`, то есть **опечатка в конфиге даёт `IllegalArgumentException` в рантайме**.

Списание предмета — самая последняя строка `heal()` ([`:87`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/service/consumable/HealingItemService.java)); все `return` выше уходят, не потратив предмет.

## Кулдауны

Два независимых механизма:

| Механизм | Ключ | Где |
|---|---|---|
| `CooldownUtils` | `(имя игрока, строковый id)` | `commons-plugin/.../util/CooldownUtils.java`, используется в `GunService.shoot` с id `"gun-shoot"` |
| `ItemCooldownService` | `(имя игрока, значение NBT `name`)` | `game-plugin/.../item/ItemCooldownService.java`, только на игровом сервере |

`ItemCooldownService.handle` ([`ItemCooldownService.java:41-49`](../game-plugin/src/main/java/dev/matswuuu/scp/item/ItemCooldownService.java)) — «проверить и сразу поставить»: `true` = можно использовать. Дополнительно ставит клиентский кулдаун на **материал** предмета ([`:38`](../game-plugin/src/main/java/dev/matswuuu/scp/item/ItemCooldownService.java)), а материал у большинства предметов один и тот же (`CLAY_BALL`), поэтому визуальный кулдаун разъезжается с логическим.

Оба механизма ключуются **по имени игрока, а не по UUID**.

## Урон

`DamageService` ([`DamageService.java:21`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)) — единственная точка нанесения урона.

`canDamage(target, damager)` ([`:29-43`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)):
1. `PlayerState.INVULNERABLE` (SCP-343) — нельзя;
2. `damager == null` считается сервером и **бьёт всегда**;
3. NBT `invulnerable` на игроке — нельзя;
4. **свои по `role.getGroup()` не бьются** — friendly fire выключен на уровне групп;
5. связанного (`PlayerState.TIED`) может бить только SCP или тот, кто его связал (`tied-player-owner`).

**События урона вызываются, но их отмена игнорируется.** `damage(...)` ([`:53-56`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)) делает `new EntityDamageByEntityEvent(...).callEvent()` и `new PlayerDamageTargetEvent(...).callEvent()`, не проверяя результат; урон применяется дальше безусловно. Слушатель, ставящий `setCancelled(true)`, ничего не остановит.

При `knockback == false` (а так вызывают все три перегрузки, [`:82,:88`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)) для игрока урон **обходит ванильный конвейер**: здоровье пишется прямо в `craftPlayer.health` и `datawatcher` ([`:71-72`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)), а смерть оформляется как `DamageSource.GENERIC` с `Float.MAX_VALUE` и подстановкой `nmsPlayer.killer` ([`:66-69`](../commons-plugin/src/main/java/dev/matswuuu/scp/damage/DamageService.java)). Броня, поглощение и щиты в расчёте не участвуют.

## Владение выброшенным предметом

`ItemOwnerListener` ([`ItemOwnerListener.java:10`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/listener/ItemOwnerListener.java)) при выбросе пишет `dropped-owner` (UUID) и в сущность-дроп, и в `ItemStack` внутри неё, а при попытке подъёма — снимает. Это то, на что опирается статистика/античит-логика вокруг «чей предмет».

## Команды

| Команда | Класс | Что |
|---|---|---|
| `/item give` | `ItemGiveCommand` | выдать предмет по имени |
| `/item menu` | `ItemMenuCommand` | открыть клиентское меню выбора |
| `/item list` | `ItemListCommand` | список определений |
| `/nbt` (+`GetNbtTagsCommand`, `GetAllNbtListCommand`) | `NbtCommand` | посмотреть теги предмета в руке / все известные ключи |

Регистрация — `SCPModule.registerCommands` ([`SCPModule.java:178-186`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)).

## Связи

- Меню выбора предмета и его дыра в проверках — [`protocol.md`](protocol.md)
- Состояния игрока (`PlayerState`, `StateMap`) и роли — [`roles.md`](roles.md)
- Предметы на карте (держатели, контейнеры, SCP-914) — [`map.md`](map.md)
