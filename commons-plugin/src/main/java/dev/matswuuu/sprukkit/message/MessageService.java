package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.message.serializer.MessageSerializer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public interface MessageService {

    Function<Iterable<GamePlayer>, Iterable<Player>> GAME_PLAYERS_FUNCTION = gamePlayers ->
            StreamSupport.stream(gamePlayers.spliterator(), false)
                    .map(GamePlayer::getPlayer)
                    .collect(Collectors.toSet());
    Function<Iterable<UUID>, Iterable<Player>> PLAYERS_IDS_FUNCTION = gamePlayers ->
            StreamSupport.stream(gamePlayers.spliterator(), false)
                    .map(Bukkit::getPlayer)
                    .collect(Collectors.toSet());

    void send(@NotNull Player player,
              @NotNull String channel,
              @Nullable Object value);

    void send(@NotNull Player player,
              @NotNull String channel,
              @Nullable Object value,
              @NotNull Class<? extends MessageSerializer> targetSerializer);

    default void send(@NotNull GamePlayer gamePlayer,
                      @NotNull String channel,
                      @Nullable Object value) {
        send(gamePlayer.getPlayer(), channel, value);
    }

    default void send(@NotNull UUID playerId,
                      @NotNull String channel,
                      @Nullable Object value) {
        send(Bukkit.getPlayer(playerId), channel, value);
    }

    void send(@NotNull Iterable<? extends Player> players,
              @NotNull String channel,
              @Nullable Object value,
              @NotNull Class<? extends MessageSerializer> targetSerializer);

    void send(@NotNull Iterable<? extends Player> players,
              @NotNull String channel,
              @Nullable Object value);

    default void send(@NotNull Supplier<Iterable<? extends Player>> playersSupplier,
                      @NotNull String channel,
                      @Nullable Object value) {
        send(playersSupplier.get(), channel, value);
    }

    void sendBulk(@NotNull Player player,
                  @NotNull String channel,
                  @Nullable Object value,
                  @NotNull BulkProperties bulkProperties);

    void sendBulk(@NotNull Player player,
                  @NotNull String channel,
                  @Nullable Object value,
                  @NotNull Class<? extends MessageSerializer> targetSerializer,
                  @NotNull BulkProperties bulkProperties);

    @NotNull
    <T> T parseMessage(@NotNull AdvancedByteBuf buffer,
                       @NotNull Class<T> type) throws MessageDeserializationException;

    @NotNull
    <T> T parseMessage(@NotNull AdvancedByteBuf buffer,
                       @NotNull Class<? extends MessageDeserializer> deserializerClass,
                       @NotNull Class<T> type) throws MessageDeserializationException;

}
