# Конфигурация и окружение

**Кратко:** конфиги — JSON-файлы в `src/main/resources/config/` каждого модуля. Библиотека `dev.matswuuu.config` **сливает все найденные файлы в одно дерево**, а код запрашивает узлы этого дерева по точечному ключу (`"scp.database.mongo"`). Имя файла в ключе не участвует. Точка сборки — `ConfigModule.init()` ([`ConfigModule.java:86`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)), наследники — `GameConfigModule`, `LobbyConfigModule`.

## Главное правило: ключ ≠ путь к файлу

```
config/database.json                  registerConfig(MongoConfig.class, "scp.database.mongo")
{                                                                        └─────┬────────┘
  "scp": {                     ◄──────────────────────────────────────────────┘
    "database": {                       путь ВНУТРИ склеенного дерева
      "mongo": { "user": … }
```

Файл `config/database.json` лежит в корне `config/`, а ключ — `scp.database.mongo`. Файл `config/scp/game.json` содержит `{"scp":{"game":{…}}}` и запрашивается как `scp.game`. Совпадение пути файла и ключа в части конфигов — совпадение, а не правило.

**Что из этого следует:** чтобы добавить конфиг, надо (а) создать POJO, (б) зарегистрировать ключ в нужном `ConfigModule`, (в) положить JSON с **вложенностью, повторяющей ключ**. Положить файл по «правильному» пути, но с плоским JSON — конфиг не найдётся.

Провайдер — `ClasspathConfigProvider("config", …)` ([`ConfigModule.java:89`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)), то есть корень поиска — ресурс `config` на classpath. Поскольку `commons-plugin` — библиотека внутри shadow-jar, её `config/*.json` попадают в тот же classpath и мержатся с конфигами конкретного плагина.

## Корневые пространства ключей

| Корень | Кто регистрирует | Примеры файлов |
|---|---|---|
| `scp` | код этого репозитория | `scp/game.json`, `scp/role.json`, `scp/item/*.json`, `arena.json`, `database.json`, `lobby.json`, `target.json`, `leaderboard.json` |
| `core` | `ConfigModule` → `core.realm` | `realm.json` |
| `sprukkit` | `ConfigModule` (`sprukkit.core.permission`, `sprukkit.resourcePack`, `sprukkit.core.donate`) + внешние либы | `permission.json`, `resourcePack.json`, `scp/donate.json`, `health.json`, `hud.json`, `screenDimmer.json` |
| `wada` | `WadaConfigModule` из `dev.matswuuu.config:wada` ([`ConfigModule.java:71`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)) | `nameTag.json`, `indicator.json`, `queue.json`, `menu/top.json`, `role.json`, `target.json` |
| `wadaAddons` | `WadaAddonsConfigModule` ([`ConfigModule.java:73`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)) | `menu/tutorial.json` |
| `profiles` | сама библиотека — оверлеи по профилю | `permission.json`, `realm.json`, `leaderboard.json` |

Корень **`sprukkit` сохранился, хотя фреймворка sprukkit в коде больше нет** — это исторические ключи, переименовывать их нельзя без правки JSON.

Один файл может содержать несколько корней: `lobby-plugin/.../config/role.json` несёт и `wada`, и `scp`; `leaderboard.json` — `profiles`, `wada` и `scp`.

## Профили

`configService.setProfiles(SCPPlugin.PROFILE)` ([`ConfigModule.java:90`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)), где `PROFILE = getenv("PROFILE")` с дефолтом **`dev`** ([`SCPPlugin.java:19`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)).

Оверлей выглядит так — база и профильное переопределение живут в одном файле:

```json
{
  "core": { "realm": { "maxPlayers": 100, "readableName": "SCP #%REALM_ID%" } },
  "profiles": {
    "prod": { "core": { "realm": { "groupName": "SCP" } } }
  }
}
```

Профили, встречающиеся в конфигах: **`prod`** (`realm.json`, `leaderboard.json`) и **`test`** (`permission.json`). Профиля `dev` в оверлеях нет ни разу, а он — дефолтный: локальный запуск без `PROFILE` получает только базовые значения.

## Подстановки

| Синтаксис | Кто раскрывает | Где встречается |
|---|---|---|
| `${MONGO_USER}`, `${MONGO_PASSWORD}`, `${MONGO_DATABASE}`, `${MONGO_PLAYER_COLLECTION}` | библиотека конфигов (не проверено — реализация вне репозитория) | `lobby-plugin/.../config/database.json` |
| `%REALM_ID%` | `RealmInitializer` ([`RealmInitializer.java:12,28-31`](../commons-plugin/src/main/java/dev/matswuuu/scp/core/realm/RealmInitializer.java)) | `realm.json` → `readableName` |

`%REALM_ID%` для отрицательного id подставляется как `TEST-<id>` ([`RealmInitializer.java:29`](../commons-plugin/src/main/java/dev/matswuuu/scp/core/realm/RealmInitializer.java)) — `REALM_ID: -1` в `docker-compose.test.yml` даёт имя `SCP #TEST--1`.

## Горячая перезагрузка

`ConfigSupplier<T>` — не значение, а поставщик: `.get()` возвращает актуальный объект, `.onReload(Consumer<T>)` подписывает на перечитывание. Так работает `RealmInitializer` ([`RealmInitializer.java:19-20`](../commons-plugin/src/main/java/dev/matswuuu/scp/core/realm/RealmInitializer.java)): применяет конфиг сразу и заново при каждом релоаде.

Перезагрузка руками — команда **`/config`** ([`ReloadConfigCommand.java:12`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/command/ReloadConfigCommand.java)), право **`simulator.config.reload`** (префикс `simulator` — остаток от другого проекта, но это реальная строка права).

**Ловушка:** сервисы, читающие `configSupplier.get()` один раз в конструкторе, релоад не увидят. Кто хочет реагировать — обязан подписаться через `onReload`.

## Валидация

Конфиг-POJO помечены `jakarta.validation`: `@NotBlank`, `@NotNull`, `@Min` — например `MongoConfig` ([`MongoConfig.java:13-22`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoConfig.java)) и `RealmConfig` ([`RealmConfig.java:16-20`](../commons-plugin/src/main/java/dev/matswuuu/scp/core/realm/RealmConfig.java)). Кто именно запускает валидатор и что происходит при нарушении — в библиотеке конфигов, **не проверено**.

## Полный список конфигов

### Регистрируются в `ConfigModule` (общие для game и lobby)

| Ключ | Класс | Файл |
|---|---|---|
| `core.realm` | `RealmConfig` | `{game,lobby}-plugin/.../config/realm.json` |
| `sprukkit.core.permission` | `PermissionConfig` | `commons-plugin/.../config/permission.json` |
| `sprukkit.resourcePack` | `ResourcePackConfig` | `commons-plugin/.../config/resourcePack.json` |
| `sprukkit.core.donate` | `DonateConfig` | `commons-plugin/.../config/scp/donate.json` |
| `scp.role` | `RoleConfig` | `commons-plugin/.../config/scp/role.json` (+ `lobby-plugin/.../config/role.json`) |
| `scp.item` | `ItemConfig` | `commons-plugin/.../config/scp/item/**.json` (10 файлов) |
| `scp.cosmetics` | `CosmeticsConfig` | `commons-plugin/.../config/scp/cosmetics/*.json` (6 файлов) |

### Только `GameConfigModule` ([`GameConfigModule.java:36-41`](../game-plugin/src/main/java/dev/matswuuu/scp/config/GameConfigModule.java))

| Ключ | Класс | Файл |
|---|---|---|
| `scp.game` | `GameConfig` | `config/scp/game.json` |
| `scp.map` | `MapConfig` | `config/scp/map/*.json` (map, scp914, warhead, tunnel, item-holder) |
| `scp.timer` | `TimerConfig` | `config/scp/timer.json` |
| `scp.reborn` | `RebornConfig` | `config/scp/reborn.json` |
| `scp.chat` | `ChatConfig` | `config/scp/chat.json` |
| `scp.rejoin` | `RejoinConfig` | `config/scp/rejoin.json` |

Плюс `config/scp/role/scp-035.json` — читается через `scp.role`/`scp.map`, отдельного ключа нет.

### Только `LobbyConfigModule` ([`LobbyConfigModule.java:33-37`](../lobby-plugin/src/main/java/dev/matswuuu/scp/config/LobbyConfigModule.java))

| Ключ | Класс | Файл |
|---|---|---|
| `scp.database.mongo` | `MongoConfig` | `config/database.json` |
| `scp.leaderboard` | `LeaderboardConfig` | `config/leaderboard.json` |
| `scp.target` | `TargetEntityConfig` | `config/target.json` |
| `scp.lobby` | `LobbyConfig` | `config/lobby.json` |
| `scp.arena` | `MultiArenaConfig` | `config/arena.json` |

`map-loader-plugin` и `queue-service` **не имеют конфигов вообще** — ни `ConfigModule`, ни ресурсов `config/`. Всё, что им нужно, приходит из переменных окружения.

## Переменные окружения

| Переменная | Кто читает | Обязательна | Дефолт / следствие отсутствия |
|---|---|---|---|
| `PROFILE` | `SCPPlugin.PROFILE` ([`SCPPlugin.java:19`](../commons-plugin/src/main/java/dev/matswuuu/scp/SCPPlugin.java)) | нет | `dev` |
| `SCP_NAMESPACE` | `GameSCPMapService:49`, `RootSCPMapService:36`, `QueueServiceImpl:34` (lobby), `App:19` (queue-service) | **да** | пространство имён socket-обмена станет `null`; в `docker-compose.dev.yml`/`.test.yml` **не задана** |
| `CONFIG_GIT_TOKEN`, `CONFIG_GIT_URL`, `CONFIG_GIT_BRANCH` | `ConfigModule` ([`ConfigModule.java:64-66`](../commons-plugin/src/main/java/dev/matswuuu/scp/config/ConfigModule.java)) | нет | передаются в поля `token`/`gitUrl`/`branch`, но **ни одним провайдером не используются**: зарегистрирован только `ClasspathConfigProvider`. Git-конфиги сейчас мертвы |
| `MONGO_USER`, `MONGO_PASSWORD`, `MONGO_DATABASE`, `MONGO_PLAYER_COLLECTION` | подстановка в `database.json` → `MongoModule` | да (только лобби) | строка подключения соберётся с литералами `${…}` |
| `SERVER_PORT` | `entrypoint.sh` → `--port` | да | сервер не стартует |
| `REALM_TYPE`, `REALM_ID` | платформа CoreAPI | да | — |
| `MULTIARENA_SERVER` | платформа (в prod только у `game-server`) | для игрового сервера | без него не будет `IMultiArenaService` → `registerControllers()` в игре упадёт |
| `TOWER_IP`, `TOWER_PORT` | платформа, `tower.c7x.dev:8587` | да | нет связи с координатором |
| `JVM_OPTS` | `entrypoint.sh` | нет | `-Xms1G -Xmx1G` |
| `DISABLE_AUTO_HELPER` | платформа | нет | — |

Секреты приходят docker-секретом `app_secrets` (файл `app_secrets.env`, в репозитории отсутствует) и сорсятся целиком в окружение: `set -a; . /run/secrets/app_secrets; set +a` ([`docker/plugin/entrypoint.sh`](../docker/plugin/entrypoint.sh)).

## Mongo

Единственный процесс с БД — **лобби**. `MongoModule.init()` ([`MongoModule.java:57`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)):

1. Собирает URI по шаблону `mongodb://%s:%s@%s/%s?replicaSet=cri0` ([`MongoModule.java:21`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)) — реплика-сет **`cri0`** захардкожен.
2. `c7xDatabase.connect(connectionString).join()` — блокирующее подключение на главном потоке при старте.
3. Создаёт `PlayerDataService(c7xDatabase, playerCollection)` и регистрирует его как `IPlayerDataService` в `CoreApi`.
4. Ставит `cacheUpdateHandler`, который сериализует `SCPGamePlayer.toDocument()` через Jackson 3 ([`MongoModule.java:37-46`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)).
5. Регистрирует платформенный `PlayerChangeConnectionStateListener`.

Хосты по умолчанию — `db2…db6.hive.c7x.dev:27017` ([`config/database.json`](../lobby-plugin/src/main/resources/config/database.json)).

**Ловушка:** `serialize()` бросает `IllegalStateException("Player not found")`, если игрока уже нет онлайн ([`MongoModule.java:39-41`](../lobby-plugin/src/main/java/dev/matswuuu/scp/database/MongoModule.java)) — то есть путь сохранения зависит от того, что игрок ещё в сети.

## Связи

- Порядок инициализации модулей — [`architecture.md`](architecture.md)
- Схемы карт (`config/rooms/*.json`, отдельный формат, не через `ConfigModule`) — [`map.md`](map.md)
- Сборка образов и деплой — [`build-deploy.md`](build-deploy.md)
