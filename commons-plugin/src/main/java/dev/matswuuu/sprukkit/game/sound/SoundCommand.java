package dev.matswuuu.sprukkit.game.sound;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@ConditionalOnProperty("sprukkit.sound.command")
@Command(
        aliases = "play-sound",
        permissions = "sprukkit.command.util.play-sound"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SoundCommand {

    SoundManager soundManager;

    @CommandHandler
    public void execute(@Sender Player player,
                        @Completer(SoundCompleter.class) String sound) {
        if (!soundManager.playSound(player, sound))
            I18n.sendTranslatableMessage(player, "sprukkit.command.default.sound.no-sound", sound);
    }

    @TabCompleter
    @Component
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public static class SoundCompleter {

        SoundManager soundManager;

        @CompleterHandler
        public List<String> complete(@Sender Player player) {
            return new ArrayList<>(soundManager.getLoadedSounds(player));
        }

    }

}
