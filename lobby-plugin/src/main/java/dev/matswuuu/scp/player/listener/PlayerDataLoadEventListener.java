package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.player.SCPPlayerFactory;
import dev.matswuuu.scp.player.SCPPlayerInitializer;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.player.persistence.SCPPlayerDocument;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;
import ru.cristalix.core.database.document.IDocument;
import tools.jackson.databind.ObjectMapper;

@Slf4j
public class PlayerDataLoadEventListener implements Listener {

    private final SCPPlayerFactory playerFactory;
    private final SCPPlayerInitializer playerInitializer;
    private final ObjectMapper objectMapper;

    public PlayerDataLoadEventListener(SCPPlayerFactory playerFactory,
                                       SCPPlayerInitializer playerInitializer,
                                       ObjectMapper objectMapper) {
        this.playerFactory = playerFactory;
        this.playerInitializer = playerInitializer;
        this.objectMapper = objectMapper;
    }

    @EventHandler
    public void onEvent(PlayerDataLoadEvent event) {
        Player player = event.getPlayer();

        try {
            SCPGamePlayer gamePlayer;
            if (event.isFirstJoin()) {
                gamePlayer = playerFactory.createPlayer(player.getUniqueId());
                playerFactory.initializeNewPlayer(gamePlayer);
            } else {
                IDocument document = event.getDocument();
                SCPPlayerDocument playerDocument = objectMapper.convertValue(document.toMap(), playerFactory.getDocumentClass());
                gamePlayer = playerDocument.read();
            }

            if (gamePlayer == null) {
                player.kickPlayer("Failed to load data");
                return;
            }

            player.setBungeePlayer(gamePlayer);
            playerInitializer.initializeData(gamePlayer);
        } catch (Exception e) {
            log.error("Failed to load player data", e);
            player.kickPlayer("Failed to load data: " + e.getMessage());
        }
    }

}
