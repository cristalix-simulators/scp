package dev.matswuuu.scp.map.item.holder;

import com.google.gson.JsonObject;
import dev.matswuuu.message.JsonUtils;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderRemovePayload;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderUpdatePayload;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.EntitiesRenderPre;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.AbstractV3;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemHolderService implements Bean {

    Map<V3, FakeEntityArmorStand> entityMap = new HashMap<>();

    private String getText(ItemStack itemStack, int amount) {
        val itemName = itemStack.getTagCompound().getString(SCPNBT.NAME);
        val localizedName = String.format(I18nPattern.ITEM_LOCALIZED_NAME, itemName);
        return I18n.of(SCPi18n.SCP_GAME_ITEM_HOLDER_AMOUNT, localizedName, amount);
    }

    @Override
    public void init() {
        MessageService.registerListener(
                ItemHolderRemovePayload.class, SCPChannel.ITEM_HOLDER_REMOVE,
                payload -> removeHolder(BlockUtil.v3(payload.getPos()))
        );
        MessageService.registerListener(
                JsonObject.class, SCPChannel.ITEM_HOLDER_SPAWN,
                payload -> {
                    for (val json : payload.getAsJsonArray("holders")) {
                        val obj = json.getAsJsonObject();
                        val pos = JsonUtils.GSON.fromJson(obj.get("pos"), V3.class);
                        val itemStack = JsonUtils.GSON.fromJson(obj.get("itemStack"), ItemStack.class);
                        val amount = obj.get("amount").getAsInt();
                        spawnHolder(pos, itemStack, amount);
                    }
                }
        );
        MessageService.registerListener(
                ItemHolderUpdatePayload.class, SCPChannel.ITEM_HOLDER_UPDATE,
                payload -> updateHolder(BlockUtil.v3(payload.getPos()), payload.getAmount())
        );

        Enginex.registerEvent(GameLoop.class, event -> {
            val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
            val playerX = playerPos.getX();
            val playerZ = playerPos.getZ();

            for (val entity : entityMap.values()) {
                val npcBB = entity.getEntityBoundingBox();
                val entityX = entity.getX() + (npcBB.getMaxX() - npcBB.getMinX()) / 2D;
                val entityZ = entity.getZ() + (npcBB.getMaxZ() - npcBB.getMinZ()) / 2D;
                val dx = playerX - entityX;
                val dz = playerZ - entityZ;
                val yaw = Math.atan2(-dx, dz) * 180D / Math.PI;
                entity.setYaw((float) yaw + 90);
            }
        });
    }

    public void spawnHolder(V3 pos, ItemStack itemStack, int amount) {
        val world = Enginex.getWorld();
        val entity = Enginex.getClientApi().entityProvider().newFakeArmorStand(world);
        entity.teleport(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, itemStack);
        entity.setCustomNameTag(getText(itemStack, amount));
        entity.setInvisible(true);
        entity.setNoGravity(true);
        entity.setAlwaysRenderNameTag(true);
        entity.getCustomNbt().put("item-holder", true);
        entity.spawn();
        entityMap.put(pos, entity);
    }

    public void removeHolder(V3 pos) {
        val entity = entityMap.remove(pos);
        if (entity == null) return;
        entity.remove();
    }

    public void updateHolder(V3 pos, int amount) {
        val entity = entityMap.get(pos);
        if (entity == null) return;
        val itemStack = entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        entity.setCustomNameTag(getText(itemStack, amount));
    }

}