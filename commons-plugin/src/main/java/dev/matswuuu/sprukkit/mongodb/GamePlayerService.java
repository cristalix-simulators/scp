package dev.matswuuu.sprukkit.mongodb;

import com.mojang.authlib.properties.Property;
import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.sprukkit.database.exception.GamePlayeUnloadException;
import dev.matswuuu.sprukkit.database.exception.GamePlayerLoadException;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import ru.cristalix.core.permissions.IPermissionService;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

@SuppressWarnings("unchecked")
@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerService {

    private static final long DEFAULT_TIMEOUT = Duration.ofMinutes(5).toMillis();

    Map<UUID, GamePlayer> gamePlayerMap = new ConcurrentHashMap<>();
    GamePlayerRepository gamePlayerRepository;
    Function<UUID, GamePlayer> gamePlayerCreateFunction;

    @Value("${sprukkit.data.mongodb.timeoutEnabled:true}")
    @Setter
    @NonFinal
    boolean timeoutEnabled;

    @Scheduled(fixedRate = 4, timeUnit = TimeUnit.MINUTES)
    public void updateGamePlayerTimeouts() {
        var gamePlayers = getOnlineGamePlayers();
        Flux.fromIterable(gamePlayers)
                .flatMap(gamePlayer ->
                        Mono.fromRunnable(() -> updatePlayerTimeout(gamePlayer))
                                .then(gamePlayerRepository.save(gamePlayer))
                                .onErrorResume(e -> {
                                    log.error("Could not save {}", gamePlayer.getId(), e);
                                    return Mono.empty();
                                })
                )
                .subscribe();
    }

    public <T extends GamePlayer> T getGamePlayer(UUID playerId) {
        return (T) gamePlayerMap.get(playerId);
    }

    public <T extends GamePlayer> Collection<T> getOnlineGamePlayers() {
        var gamePlayers = gamePlayerMap.values();
        var result = new ArrayList<T>(gamePlayers.size());

        for (GamePlayer v : gamePlayers) {
            if (v.getPlayer() != null) {
                result.add((T) v);
            }
        }

        return result;
    }

    public <T extends GamePlayer> List<T> getOnlineGamePlayers(World world) {
        return this.<T>getOnlineGamePlayers().stream()
                .filter(v -> v.getPlayer().getWorld().equals(world))
                .toList();
    }

    public <T extends GamePlayer> List<T> getOnlineGamePlayers(GameWorld gameWorld) {
        return this.getOnlineGamePlayers(gameWorld.getWorld());
    }

    public List<Player> getOnlinePlayers() {
        return getOnlineGamePlayers().stream()
                .map(GamePlayer::getPlayer)
                .toList();
    }

    public List<Player> getOnlinePlayers(World world) {
        return getOnlinePlayers().stream()
                .filter(p -> p.getWorld().equals(world))
                .toList();
    }

    public List<Player> getOnlinePlayers(GameWorld gameWorld) {
        return getOnlinePlayers(gameWorld.getWorld());
    }

    public List<UUID> getOnlinePlayerIds() {
        return gamePlayerMap.values().stream()
                .map(GamePlayer::getId)
                .toList();
    }

    private void updatePlayerTimeout(GamePlayer gamePlayer) {
        if (timeoutEnabled) {
            gamePlayer.setTimeout(System.currentTimeMillis());
        } else {
            var player = gamePlayer.getPlayer();
            if (player != null) {
                player.sendMessage("Timeout lock is disabled. Data loss is possible!");
            }
        }
    }

    public Mono<GamePlayer> loadGamePlayer(UUID playerId) {
        return gamePlayerRepository.findById(playerId)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)))
                .switchIfEmpty(Mono.fromSupplier(() -> {
                    var newGamePlayer = gamePlayerCreateFunction.apply(playerId);
                    new GamePlayerCreateEvent<>(newGamePlayer).callEvent();
                    return newGamePlayer;
                }))
                .flatMap(g -> {
                    var gamePlayer = (GamePlayer) g;
                    if (gamePlayer.getTimeout() > System.currentTimeMillis() - DEFAULT_TIMEOUT) {
                        return Mono.error(new GamePlayerLoadException("Timeout lock %s".formatted(playerId)));
                    }

                    updatePlayerTimeout(gamePlayer);
                    return gamePlayerRepository.save(gamePlayer)
                            .doOnNext(saved -> gamePlayerMap.put(playerId, (GamePlayer) saved));
                });
    }

    public Mono<Void> unloadGamePlayer(UUID playerId) throws GamePlayeUnloadException {
        return Mono.fromCallable(() -> {
                    var removed = gamePlayerMap.remove(playerId);
                    if (removed == null) {
                        throw new GamePlayeUnloadException("GamePlayer %s is not loaded".formatted(playerId));
                    }
                    return removed;
                })
                .flatMap(player ->
                        gamePlayerRepository.save(player).flatMap(g -> {
                            var gamePlayer = (GamePlayer) g;
                            gamePlayer.setTimeout(0);
                            return gamePlayerRepository.save(gamePlayer);
                        })
                )
                .then();
    }

    public void removeGamePlayer(UUID playerId) {
        gamePlayerMap.remove(playerId);
    }

    public <T extends GamePlayer> Mono<T> getOfflinePlayer(UUID playerId) {
        return gamePlayerRepository.findById(playerId);
    }

    public <T extends GamePlayer> Mono<T> updatePlayer(UUID playerId, Consumer<T> action) {
        T onlineGamePlayer = this.getGamePlayer(playerId);
        if (onlineGamePlayer != null) {
            action.accept(onlineGamePlayer);
            return Mono.just(onlineGamePlayer);
        }

        return getOfflinePlayer(playerId)
                .switchIfEmpty(Mono.empty())
                .flatMap(gamePlayer -> {
                    action.accept((T) gamePlayer);
                    return gamePlayerRepository.save(gamePlayer);
                });
    }

    @Deprecated
    public CompletableFuture<Property> getTexture(String urlKey, String digestKey, Player player) {
        var playerId = player.getUniqueId();
        return IPermissionService.get().getPermissionContext(playerId).thenCompose(context -> {
            var textures = context.getTextures();
            var url = textures.get(urlKey);
            var digest = textures.get(digestKey);
            return CompletableFuture.completedFuture(new Property(urlKey, url, digest));
        });
    }

    @Deprecated
    public CompletableFuture<Property> getSkin(Player player) {
        return getTexture("skinURL", "skinDigest", player);
    }

    @Deprecated
    public void setOriginalSkin(Player player) {
        getSkin(player).thenAccept(property ->
                PlayerUtil.setSkin(player, property.getValue(), property.getSignature())
        );
    }

    @Deprecated
    public CompletableFuture<Property> getCape(Player player) {
        return getTexture("cloakURL", "cloakDigest", player);
    }

    @Deprecated
    public void setOriginalCape(Player player) {
        getCape(player).thenAccept(property ->
                PlayerUtil.setCape(player, property.getValue(), property.getSignature())
        );
    }

}
