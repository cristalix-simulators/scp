package dev.matswuuu.scp.lobby.map.build.selection;

import dev.matswuuu.scp.lobby.map.build.BuildMapProperties;
import dev.matswuuu.scp.lobby.map.build.PlayerBuildData;
import dev.matswuuu.scp.map.build.payload.OpenBuildSchemeSelectionPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.math.NumberUtils;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SchemeSelectionMenu {

    MessageService messageService;
    BuildMapProperties buildMapProperties;

    public void open(Player player, PlayerBuildData playerData) {
        var restrictedSchemes = buildMapProperties.getRestrictedSchemes();

        var schemes = new ArrayList<OpenBuildSchemeSelectionPayload.SchemeData>();
        for (var e : playerData.getScheme().getSchemes().entrySet()) {
            var schemeId = e.getKey();
            if (restrictedSchemes.contains(schemeId)) continue;

            var scheme = e.getValue();
            var zone = scheme.getZone();
            var localizedName = I18nPattern.getSchemeName(schemeId);
            var previewImage = "";

            var schemeData = OpenBuildSchemeSelectionPayload.SchemeData.builder()
                    .id(schemeId)
                    .zone(zone)
                    .localizedName(localizedName)
                    .previewImage(previewImage)
                    .build();
            schemes.add(schemeData);
        }

        var payload = new OpenBuildSchemeSelectionPayload(schemes);
        messageService.send(player, SCPChannel.OPEN_SCHEME_SELECTION_MENU,
                payload, JsonMessageSerializer.class);
    }

}
