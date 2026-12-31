package dev.matswuuu.scp.player;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.player.persistence.SCPPlayerDocument;

import java.util.UUID;

public class SCPPlayerFactory {

    public SCPPlayerFactory() {

    }

    @SuppressWarnings("rawtypes")
    public Class<SCPPlayerDocument> getDocumentClass() {
        return SCPPlayerDocument.class;
    }

    public SCPGamePlayer createPlayer(UUID playerId) {
        SCPGamePlayer gamePlayer = new SCPGamePlayer();
        gamePlayer.setId(playerId);
        return gamePlayer;
    }

    public void initializeNewPlayer(SCPGamePlayer scpPlayer) {

    }

}
