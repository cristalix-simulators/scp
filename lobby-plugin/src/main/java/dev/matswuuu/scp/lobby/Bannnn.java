package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.twink.command.TwinkCommand;
import dev.matswuuu.twindetector.ClientHardwareService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.diamondden.api.AsyncPreLoginEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.data.PlayerDataService;

import java.util.Set;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Bannnn {

    Set<UUID> banned = Set.of(
//            UUID.fromString("863f142e-9e24-11ed-b54b-1cb72cb014ae")
//            UUID.fromString("584919a0-bed2-11ee-aa3b-1cb72cb014ae")
    );
    ClientHardwareService clientHardwareService;

    @GenericEventHandler
    public void onPlayerPreLogin(AsyncPlayerJoinEvent event) {
        var playerId = event.getPlayerId();

        for (var bannedPlayer : banned) {
            if (playerId.equals(bannedPlayer)) {
                event.disconnect(".");
                return;
            }

            var ids = Set.of(bannedPlayer, playerId).toArray(UUID[]::new);
            ClientHardwareService.ComparingOptions options = ClientHardwareService.ComparingOptions.builder().cpu(true).gpu(true).platform(true).hardwareAddress(true).build();
            double probability = this.clientHardwareService.getTwinkMatch(options, ids);

            if (probability > 0.9) {
                event.disconnect(".");
                return;
            }
        }

        event.allow();
    }

}
