package dev.matswuuu.scp.admin.listener;

import com.google.gson.FieldNamingPolicy;
import dev.matswuuu.scp.admin.AdminMenu;
import dev.matswuuu.scp.admin.AdminPanelOpenPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class AdminPanelOpenPayloadListener implements PayloadListener<AdminPanelOpenPayload> {

    @Override
    public Class<AdminPanelOpenPayload> getObjectType() {
        return AdminPanelOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ADMIN_PANEL_OPEN;
    }

    @Override
    public void onMessageReceived(AdminPanelOpenPayload payload) {
        if (Enginex.getCurrentScreen() != null) return;

        val dataList = payload.getPlayerDataList();
        new AdminMenu(dataList).open();
    }

}
