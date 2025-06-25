package dev.matswuuu.scp.plugin.item.event.item.healing;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlayerUseHealingItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    final ItemStack itemStack;

    int healthRegeneration;
    int staminaRegeneration;
    int instantHealthRegeneration;
    int instantStaminaRegeneration;

    public PlayerUseHealingItemEvent(Player who, ItemStack itemStack) {
        super(who);
        this.itemStack = itemStack;
        this.healthRegeneration = NBTUtils.getInt(itemStack, ItemNBT.HEALING_HEALTH_REGENERATION);
        this.staminaRegeneration = NBTUtils.getInt(itemStack, ItemNBT.HEALING_STAMINA_REGENERATION);
        this.instantHealthRegeneration = NBTUtils.getInt(itemStack, ItemNBT.HEALING_INSTANT_HEALTH_REGENERATION);
        this.instantStaminaRegeneration = NBTUtils.getInt(itemStack, ItemNBT.HEALING_INSTANT_STAMINA_REGENERATION);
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
