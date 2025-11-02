package dev.matswuuu.scp.lobby.arena.command.spectate;

import dev.matswuuu.scp.lobby.match.MatchService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;
import java.util.UUID;

@Command(
        aliases = "spectate"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpectateCommand {

    MatchService matchService;
    ClientHardwareService hardwareService;
    ITransferService transferService;

    @CommandHandler
    public void execute(@Sender Player player, UUID arenaId) {
        var match = matchService.getMatch(arenaId);
        if (match == null) {
            player.sendMessage("No match found");
            return;
        }

        var playerId = player.getUniqueId();
        var options = ClientHardwareService.ComparingOptions.builder()
                .cpu(true)
                .gpu(true)
                .platform(true)
                .hardwareAddress(true)
                .build();
        for (var targetId : match.getPlayers().keySet()) {
            var probability = hardwareService.getTwinkMatch(options, playerId, targetId);
            if (probability > 0.3 && !player.hasPermission("scp.spectate.twink")) {
                log.warn("Twink spectate {} and {}", playerId, targetId);
                return;
            }
        }

        var realm = RealmId.of(match.getRealm());
        var metadata = Map.of(
                "arenaId", arenaId.toString(),
                "spectate", "true"
        );
        transferService.transfer(playerId, realm, metadata);
    }

}
