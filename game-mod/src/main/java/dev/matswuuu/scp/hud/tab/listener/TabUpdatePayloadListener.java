package dev.matswuuu.scp.hud.tab.listener;

import dev.matswuuu.scp.hud.tab.TabService;
import dev.matswuuu.scp.tab.payload.TabUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TabUpdatePayloadListener implements PayloadListener<TabUpdatePayload> {

    TabService tabService;

    @Override
    public Class<TabUpdatePayload> getObjectType() {
        return TabUpdatePayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.UPDATE_TAB;
    }

    @Override
    public void onMessageReceived(TabUpdatePayload payload) {
        val groups = payload.getGroups();
        tabService.updateGroups(groups);
    }

}
