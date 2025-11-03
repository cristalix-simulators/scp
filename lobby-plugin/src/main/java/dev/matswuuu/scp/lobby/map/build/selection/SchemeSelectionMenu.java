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

    private String getParentName(String schemeId) {
        var parts = schemeId.split("-");
        var length = parts.length;
        if (length <= 1) return schemeId;

        var end = length;
        if (NumberUtils.isDigits(parts[length - 1])) {
            end--;
        }

        return String.join("-", Arrays.copyOfRange(parts, 1, end));
    }

    private int getIndex(String schemeId) {
        var parts = schemeId.split("-");
        var last = parts[parts.length - 1];
        if (NumberUtils.isDigits(last)) {
            return Integer.parseInt(last);
        } else {
            return -1;
        }
    }

    public void open(Player player, PlayerBuildData playerData) {
        var restrictedSchemes = buildMapProperties.getRestrictedSchemes();

        var schemes = new ArrayList<OpenBuildSchemeSelectionPayload.SchemeData>();
        for (var e : playerData.getScheme().getSchemes().entrySet()) {
            var schemeId = e.getKey();
            if (restrictedSchemes.contains(schemeId)) continue;

            var parentName = getParentName(schemeId);
            var index = getIndex(schemeId);
            var scheme = e.getValue();
            var zone = scheme.getZone();
            var localizedName = I18nPattern.SCHEME_NAME.formatted(parentName);
            if (index != -1) {
                localizedName = I18n.of(localizedName, index);
            }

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
