package dev.matswuuu.scp.lobby.admin.payload;

import dev.matswuuu.scp.admin.AdminPanelOpenPayload;
import dev.matswuuu.scp.admin.PlayerGameData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

import java.util.List;

@JsonPayload
public class JsonAdminPanelOpenPayload extends AdminPanelOpenPayload {

    public JsonAdminPanelOpenPayload(List<PlayerGameData> playerDataList) {
        super(playerDataList);
    }

}
