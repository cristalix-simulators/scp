# Сборка, ресурс-пак и деплой

**Кратко:** Gradle Kotlin DSL, 13 модулей, **два тулчейна Java в одном билде** (25 для сервера, 8 для клиента и общего кода). Плагины упаковываются `shadowJar` с релокацией, моды — Cristalix-бандлером с ProGuard. Доставка на сервер — не через Docker-образ, а **SSH-загрузкой jar в примонтированный том** (`deployment.gradle`). Образы содержат только рантайм.

> ⚠️ Команды ниже приведены **справочно**. Скилл онбординга запрещает запускать сборку без явного разрешения; кроме того, на машине без кред к `repo.c7x.dev` сборка невозможна — в локальном кеше Gradle нет ни одной зависимости проекта (только build-плагины).

## Тулчейны

| Java 25 | Java 8 |
|---|---|
| `commons-plugin`, `game-plugin`, `lobby-plugin`, `map-loader-plugin`, `queue-service` | `commons`, `commons-game`, `commons-lobby`, `commons-mod`, `cosmetics-data`, `game-mod`, `lobby-mod` |

`commons` — Java 8 потому, что линкуется и в мод (EngineX на Java 8), и в плагин. Любой синтаксис новее 8 в `commons`, `commons-game`, `commons-lobby`, `cosmetics-data` не соберётся, хотя IDE может подсказывать иначе.

`commons-plugin` дополнительно компилируется с `--enable-preview`, `-Xlint:-options` и `-parameters` ([`commons-plugin/build.gradle.kts`](../commons-plugin/build.gradle.kts)). `-parameters` нужен библиотеке конфигов/Jackson для имён параметров конструкторов; убрать его — сломать десериализацию. `--enable-preview` продублирован в рантайме (`docker/plugin/jvm.options`).

Общие настройки в `allprojects` ([`build.gradle.kts:135-220`](../build.gradle.kts)): группа `dev.matswuuu.scp`, версия `0.0.1`, Lombok как `compileOnly` + `annotationProcessor`, кодировка UTF-8.

## Репозитории и креды

`settings.gradle.kts` и `build.gradle.kts` берут `mavenLocal()`, `mavenCentral()` и приватный `https://repo.c7x.dev/repository/maven-public` с логином/паролем.

Имена переменных задаются в `gradle.properties` как **список альтернативных имён**, а функция `getValue(key)` ([`build.gradle.kts:222-228`](../build.gradle.kts)) берёт первое непустое из окружения или gradle-property:

| Gradle property | Ищется как env / property |
|---|---|
| `REPO_USERNAME` | `C7X_USERNAME` |
| `REPO_PASSWORD` | `C7X_PASSWORD` |
| `SSH_HOST` | `SCP_HOST` |
| `SSH_USER` | `C7X_SSH_USER` |
| `SSH_PASSPHRASE` | `C7X_SSH_PASSPHRASE` |
| `SSH_IDENTITY` | `C7X_SSH_IDENTITY` |
| `SSH_DEST` | `SCP_DEST` |
| `GITLAB_REGISTRY_USERNAME` / `GITLAB_REGISTRY_TOKEN` | `GITLAB_USERNAME` / `GITLAB_TOKEN` |

**Отсутствие любой из них валит конфигурацию всего билда**, а не только задачу деплоя: `deployment.gradle` вызывает `getValue` на этапе конфигурации ([`deployment.gradle`](../deployment.gradle), блок `ext.sshHosts`). Именно поэтому `docker/service/Dockerfile` перед сборкой экспортирует заглушки `SCP_HOST=dummy`, `C7X_SSH_USER=dummy` и т. д.

Версии — в каталоге [`gradle/libs.versions.toml`](../gradle/libs.versions.toml). Часть зависимостей объявлена **не через каталог, а строками**: `org.jetbrains:annotations:26.0.2` в `commons-plugin` (каталог при этом объявляет `26.1.0`), `gg.cristalix:enginex:5.16.5` и `gg.cristalix:particle-system:2.2.1` в `commons-mod`, весь набор `queue-service`. Правка каталога такие места не затронет.

## Упаковка

**Двойная упаковка.** В `allprojects.tasks.jar` ([`build.gradle.kts:179-184`](../build.gradle.kts)) уже включена фат-джар-логика: `from(configurations.runtimeClasspath.get().map { zipTree(it) })` плюс `duplicatesStrategy = EXCLUDE` и выброс подписей `META-INF/*.SF|DSA|RSA`. Сверху три plugin-модуля запускают `shadowJar`, который **перебивает обычный jar** (`archiveClassifier.set("")`) и добавляет релокацию:

```kotlin
relocate("com.fasterxml", "dev.matswuuu.scp.lib.com.fasterxml")
relocate("tools.jackson", "dev.matswuuu.scp.lib.tools.jackson")
relocate("jakarta",      "dev.matswuuu.scp.lib.jakarta")
```

Релокация оба Jackson'а и `jakarta` уводит под `dev.matswuuu.scp.lib`, чтобы не конфликтовать с платформенными версиями. Аннотации Jackson 2 (`JsonTypeInfo`, `JsonSubTypes`, `JsonIgnore`, `JsonProperty`) релоцируются вместе с читающим их маппером Jackson 3, поэтому связка не рвётся.

`build` в plugin-модулях зависит от `shadowJar`, а `compileJava` — от `clean` ([`game-plugin/build.gradle.kts`](../game-plugin/build.gradle.kts) и аналоги). **Инкрементальной сборки у плагинов и модов нет.**

`queue-service` shadow не использует: обычный `jar` с манифестом `Main-Class: dev.matswuuu.scp.Main` и фат-джаром из `runtimeClasspath`.

Артефакты и целевые пути (`ext` каждого модуля):

| Модуль | `sourcePath` | `outputPath` | `dockerName` |
|---|---|---|---|
| `game-plugin` | `game-plugin-0.0.1.jar` | `game-server/plugins/game-plugin.jar` | `game-server` |
| `lobby-plugin` | `lobby-plugin-0.0.1.jar` | `lobby-server/plugins/lobby-plugin.jar` | `lobby-server` |
| `map-loader-plugin` | `map-loader-plugin-0.0.1.jar` | `map-generator-server/plugins/map-loader-plugin.jar` | `map-generator-server` |
| `queue-service` | `queue-service-0.0.1.jar` | `queue-service/service.jar` | `queue-service` |
| `game-mod` | `game-mod-bundle-0.0.1.jar` | `game-server/mods/mod.jar` | — |
| `lobby-mod` | `lobby-mod-bundle-0.0.1.jar` | `lobby-server/mods/mod.jar` | — |

## Ресурс-пак

Задача `bundleResourcePack` в корневом билде ([`build.gradle.kts:28-133`](../build.gradle.kts)), группа `resourcePack`.

```bash
./gradlew bundleResourcePack   # СПРАВОЧНО — не запускать без разрешения
```

Читает **только `resources/in/`**:

| Вход | Что делает |
|---|---|
| `resources/in/mcpatcher/**.png` | для каждой текстуры пишет CIT-`.properties` в `assets/minecraft/mcpatcher/cit`; если рядом есть `.json`, считает это моделью и берёт её имя |
| `resources/in/textures` | копируется в `assets/minecraft/textures` |
| `resources/in/model` | копируется в `assets/minecraft/bedrock` |
| `resources/in/sounds/**.ogg` | копируется в `assets/scp/sounds` + генерируется `assets/scp/sounds.json` |
| `resources/resourcepack/pack.mcmeta`, `pack.png` | добавляются в корень архива |

Выход — `resources/rp/scp-rp-0.0.1.zip`, причём каталог `resources/rp` **предварительно чистится целиком** (`FileUtils.cleanDirectory`, [`build.gradle.kts:87`](../build.gradle.kts)).

Связь с кодом — через NBT: свойство `nbt.scp=<имя>` ([`build.gradle.kts:45`](../build.gradle.kts)) соответствует `SCPNBT.TEXTURE_KEY = "scp"` и значению `getTexture(itemDefinition)` (по умолчанию — имя предмета). Материал предмета в CIT задаётся картой ([`build.gradle.kts:34-39`](../build.gradle.kts)), дефолт — `CLAY_BALL`:

| Имя | Материал |
|---|---|
| `scp-268` | `blaze_rod` |
| `scp-428-v` | `flint` |
| `camouflage-enabled`, `camouflage-disabled` | `coal` |
| всё остальное | `CLAY_BALL` |

`pack_format: 3` ([`resources/resourcepack/pack.mcmeta`](../resources/resourcepack/pack.mcmeta)) — под 1.12.

**Каталоги `resources/` вне `in/` задача не читает:** `textures/` (157 файлов косметики + 14 скинов), `mcpatcher/cit/` (37), `sounds/custom/` (36), `models/`, `sounds.json/`, `asd/` (items, tank, helicopter). Часть из них — исходники для того, что выложено на `storage.c7x.dev` (см. [`client-mods.md`](client-mods.md) про `codegen/resources.json`), часть — наследие.

**Ресурс-пак раздаётся не из репозитория.** Клиенту уходит URL из конфига `sprukkit.resourcePack`:

```
https://storage.c7x.dev/matswuuu/scp/v0.0.1/resource-pack/scp-rp-0.0.1-8.zip
```

([`commons-plugin/src/main/resources/config/resourcePack.json`](../commons-plugin/src/main/resources/config/resourcePack.json)). Имя отличается от собираемого (`scp-rp-0.0.1.zip`) суффиксом **`-8`** — то есть архив выкладывается на storage вручную с инкрементом, и **после пересборки пака надо не забыть поднять этот суффикс в конфиге**, иначе клиенты продолжат тянуть старый.

## Docker

Два Dockerfile.

### `docker/plugin/Dockerfile` — рантайм без плагина

Стадия `dependencies-pull`: `maven:3.9-eclipse-temurin-25-alpine` резолвит `docker/plugin/runtime-dependencies.pom` (diamondpaper 1.4.16 + bukkit-api 1.15.16 с исключением `custom-blocks`), креды подаются как BuildKit-секреты `repo_user`/`repo_password`.

Стадия `runtime`: `eclipse-temurin:25-jre-alpine` + `libgcc`, кладёт `entrypoint.sh`, `jvm.options`, `${MODULE}/server-config/`, `paper.jar` (diamondpaper) и `plugins/CoreAPI.jar` (bukkit-api).

**Стадия сборки плагина закомментирована** ([`docker/plugin/Dockerfile:24-38`](../docker/plugin/Dockerfile)), как и строка копирования jar в образ. То есть образ **не содержит кода проекта** — jar плагина попадает в контейнер через том `./<name>-server/plugins:/server/plugins`, а мод через `./<name>-server/mods:/server/mods`. Обновление плагина = загрузить jar по SSH, перезапустить контейнер.

Побочное следствие: `runtime-dependencies.pom` — второе место, где зафиксированы версии платформы (первое — `libs.versions.toml`). Их надо править синхронно. В pom к тому же остался groupId `dev.matswuuu.nnnights`.

### `docker/service/Dockerfile` — полная сборка

`gradle:9.6-jdk25-alpine` копирует весь контекст и делает `gradle :queue-service:jar --no-daemon` с кеш-маунтом `/home/gradle/.gradle`; затем `eclipse-temurin:25-jre-alpine` с готовым `service.jar`. Заглушки SSH-переменных экспортируются, чтобы прошла конфигурация Gradle.

### Задачи Docker

`allprojects` ([`build.gradle.kts:186-219`](../build.gradle.kts)) для модулей, чьё имя оканчивается на `plugin` или `service` и не содержит `common`, регистрирует:

```bash
./gradlew :game-plugin:dockerBuild   # docker build -t registry.gitlab.com/.../game-server:latest
./gradlew :game-plugin:dockerPush    # dependsOn dockerBuild, затем docker push
```

Тег — `registry.gitlab.com/cristalix/butowka/matswuuu/scp_test/<dockerName>:latest`, **только `latest`**, версионных тегов нет. Dockerfile выбирается по суффиксу имени модуля: `service` → `docker/service/Dockerfile`, иначе `docker/plugin/Dockerfile`.

### Entrypoint

`docker/plugin/entrypoint.sh` и `docker/service/entrypoint.sh` устроены одинаково:

1. `set -a; . /run/secrets/app_secrets; set +a` — весь docker-секрет попадает в окружение;
2. дефолт `JVM_OPTS=-Xms1G -Xmx1G`;
3. путь для heap-дампа с таймстампом;
4. `exec java @jvm.options -XX:HeapDumpPath=… $JVM_OPTS -jar paper.jar --port $SERVER_PORT`.

`jvm.options` ([`docker/plugin/jvm.options`](../docker/plugin/jvm.options)) — Aikar-флаги G1, `--enable-preview`, `-DDISABLE_ALL_WORLDS=true`, `-XX:+CrashOnOutOfMemoryError` c `-XX:OnOutOfMemoryError="kill -3 %p"`, `ErrorFile=/server/crash_logs/hs_err_%p.log`, длинный список `--add-opens`/`--add-exports`/`--enable-native-access`. **`-ea` там нет** — это то, из-за чего `assert` в `SCPNBT.registerNbt` не работает (см. [`items.md`](items.md)).

## Compose

| Файл | Состояние |
|---|---|
[`docker-compose.yml`](../docker-compose.yml) | база: 4 сервиса (`lobby-server`, `game-server`, `map-generator-server`, `queue-service`), образы из GitLab-реестра, общий секрет `app_secrets`, `TOWER_IP=tower.c7x.dev`, `TOWER_PORT=8587`, тома `~/maps_cache`, `~/worlds`, логи/дампы |
[`docker-compose.prod.yml`](../docker-compose.prod.yml) | **актуальный**: `SCPL`/`SCPG`/`SCPM`/`SCPQ`, порты 48100-48103, `PROFILE=prod`, `SCP_NAMESPACE=scp-prod`, `MULTIARENA_SERVER=true` у игрового |
[`docker-compose.dev.yml`](../docker-compose.dev.yml) | **чужой**: `alien-dev-game`, `REALM_TYPE: SCP`, `MONGO_PLAYER_COLLECTION: alien-players-dev`, `CONFIG_GIT_URL` от `simulators/configs.git`; объявляет сервис `event-server`, которого нет в базовом compose (значит нет ни `image`, ни `build`) |
[`docker-compose.test.yml`](../docker-compose.test.yml) | **чужой**: `REALM_TYPE: ASIM`, `REALM_ID: -1`, `DB_COLLECTION` (переменная, которую код не читает — `database.json` подставляет `MONGO_PLAYER_COLLECTION`), `CONFIG_REPO` от `nnnights/configs.git` |

Секрет `app_secrets` читается из файла **`app_secrets.env`** рядом с compose; в репозитории его нет и быть не должно.

## Деплой по SSH

[`deployment.gradle`](../deployment.gradle) применяется ко всем проектам и создаёт по задаче на окружение:

```bash
./gradlew :game-plugin:uploadToDev      # СПРАВОЧНО
./gradlew :game-plugin:uploadToTest
./gradlew :game-plugin:uploadToProd
./gradlew uploadDockerFilesToProd       # только у корневого проекта
```

Каждая `uploadTo<Env>` зависит от `build`, берёт `build/libs/${sourcePath}` и кладёт в `${SSH_DEST}/<env>/${outputPath}`. Хост, пользователь, ключ и passphrase — одни и те же для всех трёх окружений, различается только подкаталог (`/dev`, `/test`, `/prod`).

`uploadDockerFilesTo<Env>` копирует четыре compose-файла в корень окружения.

Базовый путь на удалённой машине **захардкожен в `ext`** корневого билда: `path = "/home/matswuuu/scp"`, плюс `dev-path`/`test-path`/`prod-path` ([`build.gradle.kts:144-150`](../build.gradle.kts)). Эти `ext` в самих задачах деплоя не используются — там `SSH_DEST` — но остаются как след привязки к конкретной машине.

## CI

**CI нет.** Ни `.gitlab-ci.yml`, ни `.github/workflows` в репозитории отсутствуют, хотя реестр образов — GitLab. Сборка и публикация выполняются с машины разработчика Gradle-задачами `dockerBuild`/`dockerPush`/`uploadTo*`.

## Связи

- Порядок инициализации и что делает `onLoad` — [`architecture.md`](architecture.md)
- Env-переменные и профили конфигов — [`configuration.md`](configuration.md)
- ProGuard-настройки модов и `codegen/resources.json` — [`client-mods.md`](client-mods.md)
