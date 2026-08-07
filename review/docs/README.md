# Документация проекта SCP

Разбор кодовой базы по подсистемам: читай нужный файл, когда лезешь в соответствующую область.
Краткая всегда-загружаемая справка — в корневом [`CLAUDE.md`](../CLAUDE.md).

> ⚠️ Разобрана ветка **`0.0.1`**, HEAD `84f3a02` (2026-08-06). Файл `summary.md` в корне репозитория — **устаревший хендофф**: описанная в нём миграция Spring→`AppModule` уже завершена, а конфиги давно `.json`, а не `.yml`.
>
> ⚠️ Сборку и тесты запускать не нужно — и всё равно нельзя: зависимости лежат в приватном `repo.c7x.dev`, локально их нет. Все утверждения в этих доках получены **чтением кода**, с якорями `файл:строка`.

## Содержание

| Документ | О чём |
|---|---|
| [architecture.md](architecture.md) | 12 модулей, 4 процесса, `AppModule`/`SCPModule`, `SCPPlugin.onLoad`, порядок инициализации |
| [configuration.md](configuration.md) | как точечный ключ превращается в JSON-узел, профили, env-переменные, подключение к Mongo |
| [protocol.md](protocol.md) | 52 канала, payload, рукопожатие `scp:mod-loaded`, **граница доверия** и одинаковые FQN |
| [items.md](items.md) | конфиг → провайдер → NBT → поведение; оружие, лечение, кулдауны, `DamageService` |
| [map.md](map.md) | `MapScheme`/`MapStructure`, конвейер генерации через сервер-генератор, `EventContext`, двери и лифты |
| [roles.md](roles.md) | `Role`, `StateMap`, назначение и спавн ролей, семь менеджеров SCP |
| [game-flow.md](game-flow.md) | арена, экран загрузки, таймер, старт, волны возрождения, `MatchData`, конец матча |
| [lobby.md](lobby.md) | очередь и `queue-service`, профиль игрока в Mongo, косметика, лидерборды, метаданные на арену |
| [client-mods.md](client-mods.md) | `SCPMod`/`Bean`, бинды, что рисует клиент, ProGuard, `codegen/resources.json` |
| [build-deploy.md](build-deploy.md) | два тулчейна, shadow-релокация, ресурс-пак, Docker, SSH-деплой |

## Внешние справочники

- Соседние репозитории Cristalix в `~/IdeaProjects/Cristalix/`: `diamondpaper` (форк Paper — платформа сервера), `old-nnnights`, `skyblock-old` — примеры того же стека.
- Библиотеки `dev.matswuuu.{config,world,message}` и `gg.cristalix.{wada,enginex,bundler}` — вне репозитория, только в `repo.c7x.dev`. Их исходников на машине нет, поэтому утверждения об их внутреннем поведении в доках помечены «не проверено».

## TL;DR архитектуры

```
                        ┌────────────────────────── tower.c7x.dev:8587 ──────────────────────────┐
                        │              (платформа Cristalix: реалмы, трансферы, socket)          │
                        └───┬──────────────┬───────────────────┬──────────────────┬──────────────┘
                            │              │                   │                  │
                    ╔═══════▼══════╗ ╔═════▼═══════╗ ╔══════════▼════════╗ ╔══════▼════════╗
    REALM_TYPE      ║    SCPL      ║ ║    SCPG     ║ ║       SCPM        ║ ║     SCPQ      ║
                    ║ lobby-server ║ ║ game-server ║ ║ map-generator-srv ║ ║ queue-service ║
                    ║ :48100       ║ ║ :48101      ║ ║ :48102            ║ ║ :48103        ║
                    ╚══════╤═══════╝ ╚═════╤═══════╝ ╚══════════╤════════╝ ╚══════╤════════╝
                           │               │                    │                 │
        LobbySCPPlugin ────┘     GameSCPPlugin                MapSCPPlugin      Main/App
        + MongoModule            + GameSCPModule              RootSCPMapService (без Bukkit)
        + LobbySCPModule         (мультиарена)                (без SCPModule!)
                           │               │                    │                 │
   ┌───────────────────────┼───────────────┼────────────────────┼─────────────────┼──────────┐
   │  Mongo db2..db6       │               │                    │                 │          │
   │  профиль игрока  ◄────┘               │                    │                 │          │
   │                                       │                    │                 │          │
   │  очередь:  lobby ──PlayersJoinQueueEvent──────────────────────────────────►  queue-svc  │
   │            lobby ◄─QueuesUpdateEvent──────────────────────────────────────   queue-svc  │
   │            queue-svc ──ArenaCreatePacket──► платформа ──► createArena("SCP_NEW")        │
   │                                                                                         │
   │  карта:    game ──RequestLoadGameMapPackage──► map-gen ──схематики──► мир на диске       │
   │            game ◄─LoadGameMapPackage───────── map-gen   (namespace = $SCP_NAMESPACE)     │
   │                                                                                         │
   │  схемы карт:  map-gen/game ◄──► tmpfiles.org  (публичный файлообменник, без авторизации) │
   └─────────────────────────────────────────────────────────────────────────────────────────┘

   Клиент (EngineX, Java 8)                             Сервер (Bukkit, Java 25)
   ┌──────────────────────────┐                         ┌────────────────────────────┐
   │ game-mod / lobby-mod     │  scp:mod-loaded ───────►│ DeferredMessageHandler     │
   │   extends SCPMod         │                         │   (буфер до рукопожатия)   │
   │   beans: Bean.init()     │◄── 39 каналов сервер→кл │ MessageService             │
   │   HUD, меню, 3D, партиклы│                         │   PayloadListener<T>       │
   │                          │─── 13 каналов кл→сервер►│   ⚠ проверок почти нет     │
   └──────────────────────────┘                         └────────────────────────────┘
             общий код: commons (SCPChannel, SCPNBT) · commons-game/lobby (payload) · cosmetics-data

   Внутри игрового сервера, на каждую арену:
      GameSCPArena ──getContext()──► EventContext:  every(ticks) · subscribe(Event) · after(ticks)
                        ▲
      LifecycleManager ─┴─ preinitialize (карта загружена) → initialize (игра началась) → stop
                            22 GameLifecycle, порядок обхода НЕ определён (HashSet)
```

## Покрытие

Разобрано **1038 файлов** репозитория (543 `.java`, ~31 900 строк Java).

- **Прочитано целиком:** вся инфраструктура сборки и деплоя (27 файлов), ядро `commons-plugin` (модули, конфиг, Jackson, item-слой, map-модель, роли, игрок, урон), все точки входа четырёх процессов, `map-loader-plugin` целиком, ключевые сервисы `game-plugin` (`GameService`, `TimerService`, `LifecycleManager`, `GameSCPMapService`, `DoorService`, `GameRoleService`, `GameMatchService`) и `lobby-plugin` (`QueueServiceImpl`, `MongoModule`, `LobbyRoleService`, персистентность, листенеры входа).
- **Просканировано по сигнатурам:** DTO и payload (`commons-game`, `commons-lobby`, `cosmetics-data`), 14 NBT-провайдеров, 20 схем и структур карты, менеджеры SCP (иерархия, константы, подписки — без построчного разбора тел), UI клиентских модов.
- **Не разбиралось:** 396 ассетов ресурс-пака (png/ogg/mp3/model) и `localization/en_US.json` — бинарные и переводные данные. Из крупных исходников построчно не читались `SCPi18n.java` (713 строк i18n-констант), `Schematic.java` (563 — таблицы поворотов блоков), `CancellableEventListener.java` в лобби (602), `WorldUtil.java` (429), `NBTUtils.java` (397 — прочитаны сигнатуры и реализация базовых методов), UI-классы `lobby-mod/cosmetics/**` и `lobby-mod/simulator/**`.

Реестр покрытия с разбивкой по ярусам — `.claude/onboarding-ledger.md`. Там же список подозрительных мест, найденных по ходу, — материал для `/codebase-audit`.
