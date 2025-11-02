package dev.matswuuu.scp.match.listener;

import dev.matswuuu.scp.match.ActiveMatchMenu;
import dev.matswuuu.scp.match.MatchData;
import dev.matswuuu.scp.match.payload.OpenActiveMatchMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

import java.util.Comparator;

@Component
public class OpenActiveMatchMenuPayloadListener
        implements PayloadListener<OpenActiveMatchMenuPayload> {

    @Override
    public Class<OpenActiveMatchMenuPayload> getObjectType() {
        return OpenActiveMatchMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.MATCH_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenActiveMatchMenuPayload payload) {
        if (Enginex.getCurrentScreen() instanceof ActiveMatchMenu) return;
        val matches = payload.getMatches();
        matches.sort(Comparator.comparingLong(MatchData::getStartTime));
        new ActiveMatchMenu(matches).open();
    }

}
