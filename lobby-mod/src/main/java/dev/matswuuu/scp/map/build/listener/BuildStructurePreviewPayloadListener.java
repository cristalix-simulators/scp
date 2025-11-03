package dev.matswuuu.scp.map.build.listener;

import dev.matswuuu.scp.map.build.BuildMapService;
import dev.matswuuu.scp.map.build.Scheme;
import dev.matswuuu.scp.map.build.payload.BuildStructurePreviewPayload;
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
public class BuildStructurePreviewPayloadListener
        implements PayloadListener<BuildStructurePreviewPayload> {

    BuildMapService buildService;

    @Override
    public String getChannel() {
        return SCPChannel.BUILD_STRUCTURE_PREVIEW;
    }

    @Override
    public Class<BuildStructurePreviewPayload> getObjectType() {
        return BuildStructurePreviewPayload.class;
    }

    @Override
    public void onMessageReceived(BuildStructurePreviewPayload payload) {
        val blocks = payload.getBlocks();
        val scheme = new Scheme(blocks);
        buildService.setCurrentScheme(scheme);
    }

}
