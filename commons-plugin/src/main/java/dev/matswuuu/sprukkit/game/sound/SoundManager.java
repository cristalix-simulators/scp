package dev.matswuuu.sprukkit.game.sound;

import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Класс для проигрывания звуков
 */
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SoundManager {

    /**
     * Все загруженные звуки игроков
     */
    Map<UUID, Map<String, Integer>> playersSounds = new HashMap<>();

    /**
     * Проигрывает звук на клиенте.
     * Имеет задержку в 800 миллисекунд для предотвращения
     * спама пакетами.
     * @param player Игрок
     * @param soundName Название звука
     * @return true - если звук был проигран, false - если нет
     */
    @Cooldown(
            id = "sound",
            value = 800L,
            timeUnit = TimeUnit.MILLISECONDS,
            message = ""
    )
    public Boolean playSound(Player player, String soundName) {
        var playerId = player.getUniqueId();
        if (!playersSounds.containsKey(playerId)) return false;

        var playerSoundMap = playersSounds.get(playerId);
        if (!playerSoundMap.containsKey(soundName)) return false;

        var soundId = playerSoundMap.get(soundName);
        ModTransferManager.get().send("sprukkit:play-sound", playerId, soundId);
        return true;
    }

    /**
     * @return Все загруженные звуки игрока
     */
    public Collection<String> getLoadedSounds(UUID playerId) {
        return playersSounds.containsKey(playerId) ?
                playersSounds.get(playerId).keySet() : Set.of();
    }

    /**
     * @return Все загруженные звуки игрока
     */
    public Collection<String> getLoadedSounds(Player player) {
        return getLoadedSounds(player.getUniqueId());
    }

    /**
     * @return Все загруженные звуки игрока
     */
    public Collection<String> getLoadedSounds(GamePlayer gamePlayer) {
        return getLoadedSounds(gamePlayer.getId());
    }

    /**
     * Вызывается, когда звуки игрока были
     * загружены на клиенте
     */
    @MessageHandler("sprukkit:load-sounds")
    public void onSoundsUpdate(@Sender Player player, AdvancedByteBuf data) {
        var sounds = data.readStringList();
        var soundMap = sounds.stream()
                .collect(Collectors.toMap(s -> s, sounds::indexOf));
        playersSounds.put(player.getUniqueId(), soundMap);
    }

    @GenericEventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        playersSounds.remove(event.getPlayer().getUniqueId());
    }

}
