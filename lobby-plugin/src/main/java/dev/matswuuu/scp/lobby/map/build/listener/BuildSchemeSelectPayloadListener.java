package dev.matswuuu.scp.lobby.map.build.listener;

import dev.matswuuu.scp.lobby.map.build.BuildMapService;
import dev.matswuuu.scp.map.build.payload.BuildSchemeSelectPayload;
import dev.matswuuu.scp.map.build.payload.BuildStructurePlacePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BuildSchemeSelectPayloadListener
        implements PayloadListener<BuildSchemeSelectPayload> {

    BuildMapService buildMapService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.SELECT_SCHEME;
    }

    @Override
    public void onMessage(Player player, BuildSchemeSelectPayload payload) {
        var schemeId = payload.getSchemeId();
        buildMapService.selectScheme(player, schemeId);
    }

}
