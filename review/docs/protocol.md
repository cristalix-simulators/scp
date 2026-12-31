# Протокол клиент↔сервер и граница доверия

**Кратко:** клиент (мод на EngineX) и сервер (плагин) обмениваются JSON-сообщениями по именованным каналам. Реестр каналов один на обе стороны — `SCPChannel` ([`commons/.../util/SCPChannel.java:9`](../commons/src/main/java/dev/matswuuu/scp/util/SCPChannel.java)), **52 канала**. Транспорт — `dev.matswuuu.message` (`MessageService` на сервере, `MessageService.get()` на клиенте). **Входящие от клиента сообщения почти нигде не проверяются** — раздел «Граница доверия» ниже перечисляет конкретику.

## Реестр каналов

51 канал из 52 имеет префикс `scp:` (`SCPChannel.DELIMITER`, [`SCPChannel.java:13`](../commons/src/main/java/dev/matswuuu/scp/util/SCPChannel.java)). Исключение — `CLIENT_INFO = "mtsw:info"` ([`SCPChannel.java:15`](../commons/src/main/java/dev/matswuuu/scp/util/SCPChannel.java)).

`registerChannel` ([`SCPChannel.java:94`](../commons/src/main/java/dev/matswuuu/scp/util/SCPChannel.java)) бросает `IllegalArgumentException` при дубликате — уникальность каналов гарантирована на этапе инициализации класса. (Сравни с `SCPNBT`, где та же проверка сделана через `assert` и потому не работает — см. [`items.md`](items.md).)

Строки каналов сокращены и не совпадают с именами константы: `GUN_RELOAD` → `scp:gun-recharge`, `MICRO_HID_STOP` → `scp:mh-stop`, `SCP_914_UPDATE` → `scp:914-upd-mode`. Грепать надо по строке из `SCPChannel`, а не по догадке.

## Рукопожатие: `scp:mod-loaded`

Мод в конце `asyncOnLoad()` отправляет `ModTransfer().writeString("scp-mod").send("scp:mod-loaded")` ([`SCPMod.java:108-110`](../commons-mod/src/main/java/dev/matswuuu/scp/SCPMod.java)).

Сервер поднимает `DeferredMessageHandler(plugin, "scp:mod-loaded")` с `QueueInfo("scp", Set.of("scp-mod"), QueueInfo.Action.PASS)` ([`SCPModule.java:135-137`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPModule.java)). Смысл: сообщения в очереди `"scp"` **буферизуются, пока мод не отчитался о загрузке**, иначе первые пакеты уходили бы в пустоту. Отсюда следует, что порядок «сервер послал → клиент получил» гарантирован только после рукопожатия.

## Клиент → сервер: полный перечень

Это **вся** поверхность атаки со стороны клиента — **14 отправок `sendJson` на 13 каналов** плюс рукопожатие через `ModTransfer`.

| Канал | Что отправляет клиент | Обработчик на сервере | Проверки на сервере |
|---|---|---|---|
| `scp:item-select` | голая строка — имя предмета ([`ItemSelectMenu.java:111`](../commons-mod/src/main/java/dev/matswuuu/scp/item/menu/ItemSelectMenu.java)) | `ItemSelectPayloadListener` ([`:23`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/menu/listener/ItemSelectPayloadListener.java)) | **нет никаких** — предмет выдаётся в инвентарь |
| `scp:cms-buy` | `BuyCosmeticsPayload{itemName}` ([`ConfirmationModal.java:82`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/element/modal/ConfirmationModal.java)) | `BuyCosmeticsPayloadListener` ([`:31`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/listener/BuyCosmeticsPayloadListener.java)) | **нет** — списание помечено `// TODO` |
| `scp:cms-equ` | `EquipCosmeticsPayload{itemName}` ([`CosmeticsItemElement.java:64`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/element/item/CosmeticsItemElement.java)) | `EquipCosmeticsPayloadListener` ([`:27`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/listener/EquipCosmeticsPayloadListener.java)) | владение предметом не проверяется здесь |
| `scp:cms-rem` | `RemoveCosmeticsPayload` ([`DefaultCosmeticsItemElement.java:40`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/element/item/DefaultCosmeticsItemElement.java)) | `RemoveCosmeticsPayloadListener` | — |
| `scp:cms-load-req` | `LoadCosmeticsCategoryRequestPayload` ([`CosmeticsMenu.java:206`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/CosmeticsMenu.java)) | `LoadCosmeticsCategoryRequestPayloadListener` | — |
| `scp:cms-l-ubx` | `UnboxLootBoxPayload{lootBoxId, amount}` ([`CosmeticsLootBoxMenu.java:33`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java)) | `UnboxLootBoxPayloadListener` ([`:25`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/UnboxLootBoxPayloadListener.java)) | `amount` принимается как есть и идёт в `IntStream.range(0, amount)` |
| `scp:cms-l-rload` | `RequestLoadRewardsPayload` ([`CosmeticsLootBoxMenu.java:40`](../lobby-mod/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java)) | `RequestLoadRewardsPayloadListener` | — |
| `scp:914-start` | `SCP914StartPayload{id}` ([`SCP914StructureControlElement.java:71`](../game-mod/src/main/java/dev/matswuuu/scp/map/scp914/element/SCP914StructureControlElement.java)) | `SCP914StartPayloadListener` ([`:24`](../game-plugin/src/main/java/dev/matswuuu/scp/map/scp914/listener/SCP914StartPayloadListener.java)) | ни дистанции, ни прав — по `id` находится структура и запускается |
| `scp:914-set-mode` | `SCP914SetModePayload{id, mode}` ([`:48,:54`](../game-mod/src/main/java/dev/matswuuu/scp/map/scp914/element/SCP914StructureControlElement.java)) | `SCP914SetModePayloadListener` | — |
| `scp:elev-select` | голое число — индекс этажа ([`ElevatorService.java:114`](../commons-mod/src/main/java/dev/matswuuu/scp/map/elevator/ElevatorService.java)) | `PlayerSelectElevatorFloorPayloadListener` ([`:25`](../game-plugin/src/main/java/dev/matswuuu/scp/map/elevator/listener/PlayerSelectElevatorFloorPayloadListener.java)) | **есть**: `elevatorService.getElevator(player) == null → return` |
| `scp:cmflg-choose` | `CamouflageSelectionChoosePayload` ([`CamouflageRoleSelectionMenu.java:82`](../commons-mod/src/main/java/dev/matswuuu/scp/item/camouflage/CamouflageRoleSelectionMenu.java)) | лямбда `camouflageManager::onCamouflageSelectionChoose` ([`GameSCPModule.java:172-174`](../game-plugin/src/main/java/dev/matswuuu/scp/GameSCPModule.java)) | внутри менеджера |
| `scp:gun-recharge` | `null` ([`GunService.java:116`](../commons-mod/src/main/java/dev/matswuuu/scp/item/weapon/gun/GunService.java)) | `PlayerRechargeGunPayloadListener<Void>` ([`:25`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/listener/weapon/gun/PlayerRechargeGunPayloadListener.java)) | внутри `GunService.rechargeGun` |
| `scp:mh-stop` | `null` ([`GunService.java:128`](../commons-mod/src/main/java/dev/matswuuu/scp/item/weapon/gun/GunService.java)) | `PlayerStopMicroHIDPayloadListener` | внутри менеджера |
| `scp:mod-loaded` | `"scp-mod"` | `DeferredMessageHandler` | рукопожатие |

Остальные 39 каналов — **односторонние, сервер → клиент** (открытие меню, спавн дверей/лифтов/держателей предметов, обновление таба и таймера, свечение, партиклы косметики). Их клиент только слушает.

## Граница доверия

**Считать входящее от клиента произвольным.** Мод — обычный клиентский код, подменяемый игроком; ни подписи, ни nonce, ни серверного состояния «меню открыто» в протоколе нет.

Конкретно проверено по коду:

1. **`ItemSelectMenu` не хранит состояния.** `open()` ([`ItemSelectMenu.java:22-26`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/menu/ItemSelectMenu.java)) просто отправляет клиенту список предметов и забывает об этом. Сервер не помнит, кому и какие группы предметов он показал. Значит `scp:item-select` принимается от любого игрока с любым именем предмета в любой момент.

2. **Выдача предмета без проверок.** `ItemSelectPayloadListener.onMessage` ([`:23-26`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/menu/listener/ItemSelectPayloadListener.java)) — три строки: взять имя, получить `ItemStack`, `addItem`. Ни права, ни принадлежности к группе, ни живости игрока.

3. **Покупка косметики ничего не списывает.** `BuyCosmeticsPayloadListener` ([`:35-41`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/listener/BuyCosmeticsPayloadListener.java)) содержит `// TODO: add donate and coins logic` и безусловно добавляет предмет в `purchased`. Строка `donateService.buy()` закомментирована.

4. **Донат-лутбоксы выдают награды бесплатно.** В `CosmeticsLootBoxMenu.unbox` ветка `lootBoxProperties.isDonate()` возвращает награды сразу, а реальная оплата закомментирована (`// TODO: Uncomment later`, [`CosmeticsLootBoxMenu.java:114-124`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java)). Списание монет работает только в `else`-ветке (не-донатные боксы).

5. **`amount` лутбокса приходит от клиента** и напрямую задаёт длину `IntStream.range(0, amount)` ([`CosmeticsLootBoxMenu.java:98`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java)); цена берётся как `getPriceMap().get(amount)` — значение вне карты цен даёт не отказ, а падение.

6. **Право обхода оплаты — `sprukkit.donate.bypass`** ([`CosmeticsLootBoxMenu.java:103`](../lobby-plugin/src/main/java/dev/matswuuu/scp/cosmetics/lootbox/CosmeticsLootBoxMenu.java)).

Единственный обработчик с реальной серверной проверкой — лифт: сервер сам смотрит, в лифте ли игрок ([`PlayerSelectElevatorFloorPayloadListener.java:26-28`](../game-plugin/src/main/java/dev/matswuuu/scp/map/elevator/listener/PlayerSelectElevatorFloorPayloadListener.java)).

Это не «ещё не написано» в смысле неизвестности: это текущее фактическое поведение ветки `0.0.1`. Список дефектов с якорями сложен в `.claude/onboarding-ledger.md` для `/codebase-audit`.

## Рассинхрон формы payload

На двух каналах клиент отправляет **скаляр**, а сервер ждёт **объект**:

| Канал | Клиент отправляет | Сервер десериализует в |
|---|---|---|
| `scp:item-select` | `String name` ([`ItemSelectMenu.java:111`](../commons-mod/src/main/java/dev/matswuuu/scp/item/menu/ItemSelectMenu.java)) | `ItemSelectPayload{String itemName}` ([`ItemSelectPayload.java:10`](../commons-plugin/src/main/java/dev/matswuuu/scp/item/menu/payload/ItemSelectPayload.java)) |
| `scp:elev-select` | `int floorIndex` ([`ElevatorService.java:114`](../commons-mod/src/main/java/dev/matswuuu/scp/map/elevator/ElevatorService.java)) | `PlayerSelectElevatorFloorPayload{int floor}` ([`:11`](../commons-game/src/main/java/dev/matswuuu/scp/map/elevator/payload/PlayerSelectElevatorFloorPayload.java)) |

Ни у одного из этих payload нет delegating-конструктора, который принял бы JSON-скаляр. **Не проверено** запуском, но по коду обе десериализации должны падать.

## Один FQN — два разных класса

Клиентская и серверная реализации одной сущности часто носят **одинаковое полное имя** в разных модулях. Всего таких пар — **36**.

Примеры: `dev.matswuuu.scp.map.door.DoorService` есть в `commons-mod` (EngineX-рендер дверей) и в `game-plugin` (серверная логика); `dev.matswuuu.scp.map.scp914.SCP914Manager` — в `game-mod` и `game-plugin`; `dev.matswuuu.scp.item.menu.ItemSelectMenu` — в `commons-mod` и `commons-plugin`.

**Следствие для работы:** поиск по имени класса даёт два файла, и надо каждый раз понимать, на какой ты стороне. Импорт «того же» класса из соседнего модуля компилируется молча.

Три пары попадают на **один classpath** и потому реально конфликтуют:

| Класс | Модули | Сборка |
|---|---|---|
| `dev.matswuuu.scp.map.scp914.payload.SCP914SetModePayload` | `commons-game` + `commons-mod` | оба в classpath `game-mod`; версии **различаются** — в `commons-game` есть `getMode()`, возвращающий `SCP914Mode`, в `commons-mod` его нет |
| `dev.matswuuu.scp.map.scp914.payload.SCP914StartPayload` | `commons-game` + `commons-mod` | версии идентичны (кроме перевода строки) |
| `dev.matswuuu.scp.element.CloseText` | `commons-mod` + `lobby-mod` | версии различаются: в `lobby-mod` добавлен `setOriginAndAlign(Relative.TOP_RIGHT)` |

Конфликт замаскирован `jar { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }` в `game-mod/build.gradle.kts` и `lobby-mod/build.gradle.kts` — при упаковке лишняя копия просто отбрасывается, какая именно, зависит от порядка.

## Как добавить канал

1. Константа в `SCPChannel` ([`commons/.../SCPChannel.java`](../commons/src/main/java/dev/matswuuu/scp/util/SCPChannel.java)) — модуль **Java 8**, синтаксис новее не пройдёт.
2. Payload-класс: общий для клиента и сервера — в `commons-game` (арена) или `commons-lobby` (лобби); только серверный — рядом с обработчиком. **Не** создавать одноимённый класс в `commons-mod`, иначе получится четвёртый конфликт из таблицы выше.
3. Сервер: `PayloadListener<T>` с `getChannel()` + регистрация в `registerMessageListeners` соответствующего модуля.
4. Клиент: `MessageService.registerListener(Payload.class, SCPChannel.X, handler)` в `init()` бина, **и бин обязан быть зарегистрирован** через `registerBean` — иначе `init()` не вызовется (так сейчас потерян `CosmeticsParticleService` в моде, см. реестр).

## Связи

- Порядок регистрации слушателей — [`architecture.md`](architecture.md)
- NBT-ключи предметов, разделяемые с клиентом — [`items.md`](items.md)
- Клиентские моды целиком — [`client-mods.md`](client-mods.md)
