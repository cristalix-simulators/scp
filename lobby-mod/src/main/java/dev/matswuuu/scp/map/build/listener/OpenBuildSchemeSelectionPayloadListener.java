package dev.matswuuu.scp.map.build.listener;

import dev.matswuuu.scp.map.build.BuildMapService;
import dev.matswuuu.scp.map.build.Scheme;
import dev.matswuuu.scp.map.build.payload.BuildStructurePreviewPayload;
import dev.matswuuu.scp.map.build.payload.OpenBuildSchemeSelectionPayload;
import dev.matswuuu.scp.map.build.selection.SchemeSelectionMenu;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
public class OpenBuildSchemeSelectionPayloadListener
        implements PayloadListener<OpenBuildSchemeSelectionPayload> {

    @Override
    public String getChannel() {
        return SCPChannel.OPEN_SCHEME_SELECTION_MENU;
    }

    @Override
    public Class<OpenBuildSchemeSelectionPayload> getObjectType() {
        return OpenBuildSchemeSelectionPayload.class;
    }

    @Override
    public void onMessageReceived(OpenBuildSchemeSelectionPayload payload) {
        val schemes = payload.getSchemes();
        new SchemeSelectionMenu(schemes).open();
    }

}
