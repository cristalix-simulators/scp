package dev.matswuuu.sprukkit.twink.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.UUID;

@Command(
        aliases = "twink",
        permissions = "sprukkit.twink"
)
@ConditionalOnProperty("mongodb.hardware.enable")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TwinkCommand {

    ClientHardwareService clientHardwareService;

    @CommandHandler
    public void execute(@Sender CommandSender sender, String line) {
        var ids = Arrays.stream(line.split(","))
                .map(v -> {
                    var player = Bukkit.getPlayer(v);
                    return player == null ? UUID.fromString(v) : player.getUniqueId();
                })
                .toArray(UUID[]::new);
        var options = ClientHardwareService.ComparingOptions.builder()
                .cpu(true)
                .gpu(true)
                .platform(true)
                .hardwareAddress(true)
                .build();
        var probability = clientHardwareService.getTwinkMatch(options, ids);
        sender.sendMessage("Twink match probability: %s%%".formatted(probability * 100));
    }

}
