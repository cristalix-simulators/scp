package dev.matswuuu.scp.inventory.listener;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import dev.matswuuu.scp.inventory.InventoryMenu;
import dev.matswuuu.scp.inventory.payload.RoleInventoryOpenPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.ItemTool;
import dev.xdark.clientapi.item.ItemTools;
import gg.cristalix.enginex.transfer.ModTransfer;
import io.netty.buffer.Unpooled;
import lombok.val;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Base64;

@Component
public class RoleInventoryOpenMessageListener implements PayloadListener<RoleInventoryOpenPayload> {

    @Override
    public Class<RoleInventoryOpenPayload> getObjectType() {
        return RoleInventoryOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ROLE_INVENTORY_OPEN;
    }

    @Override
    public void onMessageReceived(RoleInventoryOpenPayload payload) {
        val roleName = payload.getRoleName();
        val itemMap = payload.getItemMap();
        new InventoryMenu(roleName, itemMap).open();
    }

}
