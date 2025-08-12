package dev.matswuuu.scp.plugin.item.event.item.healing;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlayerUseHealingItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    final ItemStack itemStack;

    int healthRegeneration;
    double staminaRegeneration;
    int instantHealthRegeneration;
    double instantStaminaRegeneration;

    public PlayerUseHealingItemEvent(Player who, ItemStack itemStack) {
        super(who);
        this.itemStack = itemStack;
        this.healthRegeneration = NBTUtils.getInt(itemStack, SCPNBT.HEALING_HEALTH_REGENERATION);
        this.staminaRegeneration = NBTUtils.getDouble(itemStack, SCPNBT.HEALING_STAMINA_REGENERATION);
        this.instantHealthRegeneration = NBTUtils.getInt(itemStack, SCPNBT.HEALING_INSTANT_HEALTH_REGENERATION);
        this.instantStaminaRegeneration = NBTUtils.getDouble(itemStack, SCPNBT.HEALING_INSTANT_STAMINA_REGENERATION);
    }

    public String getItemType() {
        return ItemUtil.getItemType(itemStack);
    }

    public String getItemName() {
        return ItemUtil.getItemName(itemStack);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

}
