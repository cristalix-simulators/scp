package dev.matswuuu.scp.item.service.consumable;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.event.item.healing.PlayerUseHealingItemEvent;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.item.data.consumable.ConsumingItem;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HealingItemService {

    Set<ConsumingItem> items = new HashSet<>();
    SessionPlayerService playerService;

    private boolean activate(ConsumingItem consumingItem) {
        var current = System.currentTimeMillis();
        if (consumingItem.getActivationTime() > current) return false;

        var gamePlayer = playerService.getSessionPlayer(consumingItem.getPlayerId());
        if (gamePlayer == null) return true;
        if (gamePlayer.getPlayer().isDead()) return true;

        gamePlayer.setHealth(gamePlayer.getHealth() + consumingItem.getHealthRegeneration());
        gamePlayer.setStamina(gamePlayer.getStamina() + (int) (SCPPlayer.MAX_STAMINA * consumingItem.getStaminaRegeneration()));

        return current > consumingItem.getRemoveTime();
    }

    public void activate() {
        var removed = items.stream()
                .filter(this::activate)
                .collect(Collectors.toSet());
        items.removeAll(removed);
    }

    public void heal(SCPPlayer gamePlayer) {
        var player = gamePlayer.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        var clone = ItemUtil.clone(itemStack, v -> v.setAmount(1));

        var stateMap = gamePlayer.getStateMap();
        var usageDuration = NBTUtils.getLong(clone, SCPNBT.CONSUMABLE_USAGE_DURATION);
        if (stateMap.containsKey(PlayerState.FLASHED)) return;
        if (usageDuration > 0 && stateMap.containsKey(PlayerState.HEALING)) return;

        if (itemStack.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }

        var event = new PlayerUseHealingItemEvent(player, itemStack);
        event.callEvent();

        var instantHealthRegeneration = event.getInstantHealthRegeneration();
        var instantStaminaRegeneration = event.getInstantStaminaRegeneration();
        gamePlayer.setHealth(gamePlayer.getHealth() + instantHealthRegeneration);
        gamePlayer.setStamina(gamePlayer.getStamina() + (int) (SCPPlayer.MAX_STAMINA * instantStaminaRegeneration));

        NBTUtils.getNbtTag(itemStack).getList(SCPNBT.HEALING_REMOVE_EFFECTS, 8).list.stream()
                .map(v -> PlayerState.valueOf(((NBTTagString) v).data))
                .forEach(state -> gamePlayer.getStateMap().remove(state));

        var activationTime = System.currentTimeMillis() + usageDuration;

        if (usageDuration > 0) {
            stateMap.put(PlayerState.HEALING, activationTime);
            new ModTransfer()
                    .writeLong(usageDuration)
                    .send(SCPChannel.PLAYER_CONFUSE, player);
            HudUtil.useItem(player, clone, SCPi18n.SCP_GAME_HUD_USE_CONSUMABLE, usageDuration);
        }

        var healthRegeneration = event.getHealthRegeneration();
        var staminaRegeneration = event.getStaminaRegeneration();
        var removeTime = activationTime + NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION);
        var consumingItem = new ConsumingItem(gamePlayer.getId(), healthRegeneration, staminaRegeneration, activationTime, removeTime);
        items.add(consumingItem);
    }

}
