package dev.matswuuu.scp.item.listener.weapon.grenade;

import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.scp.item.service.weapon.grenade.GrenadeService;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeListener implements Listener {

    SessionPlayerService playerService;
    GrenadeService grenadeService;
    DamageService damageService;
    Wada wada;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        if (ItemUtil.getItemType(player).equals(SCPNBT.GRENADE_TYPE)) {
            var gamePlayer = playerService.getSessionPlayer(player);
            grenadeService.throwGrenade(gamePlayer);
        }
    }

    @EventHandler
    public void onExplodeDamage(GrenadeExplodeEvent event) {
        var grenade = event.getThrownGrenade();
        var itemStack = grenade.getItemStack();
        if (!NBTUtils.hasKey(itemStack, SCPNBT.FRAG_GRENADE_MAX_DAMAGE)) return;

        var thrower = grenade.getThrower();
        var grenadeLocation = grenade.getEntity().getLocation();
        var maxDamage = NBTUtils.getInt(itemStack, SCPNBT.FRAG_GRENADE_MAX_DAMAGE);

        for (var entity : event.getVictims()) {
            var distance = entity.getLocation().distanceSquared(grenadeLocation);
            var damagePercent = 1 - distance / Math.pow(grenade.getRadius(), 2);
            var damage = maxDamage * damagePercent;
            if (damage >= 1) {
                damageService.damage(entity, thrower, damage);
            }
        }
    }

    @EventHandler
    public void onExplodeFlash(GrenadeExplodeEvent event) {
        var grenade = event.getThrownGrenade();
        var itemStack = grenade.getItemStack();
        if (!NBTUtils.hasKey(itemStack, SCPNBT.FLASH_GRENADE_FLASH_DURATION)) return;

        var duration = NBTUtils.getLong(itemStack, SCPNBT.FLASH_GRENADE_FLASH_DURATION);
        var removeTime = System.currentTimeMillis() + duration * 1_000;
        var screenDimmerManager = wada.getScreenDimmerManager();

        for (var entity : event.getVictims()) {
            if (!(entity instanceof Player player)) continue;

            var gamePlayer = playerService.getSessionPlayer(player);
            if (gamePlayer.getStateMap().containsKey(PlayerState.FLASHED_INVULNERABLE)) continue;

            gamePlayer.getStateMap().put(PlayerState.FLASHED, removeTime);
            var screenDimmer = ScreenDimmer.builder()
                            .color(Palette.WHITE)
                            .fadeInTime(0)
                            .fadeOutTime(0)
                            .displayTime(duration)
                            .build();
            screenDimmerManager.show(screenDimmer, player);
            new ModTransfer()
                    .writeLong(duration)
                    .send(SCPChannel.FLASH_GRENADE_EXPLODE, player);
        }
    }

    @EventHandler
    public void onMerge(ItemMergeEvent event) {
        var itemStack = event.getEntity().getItemStack();
        var cancelled = NBTUtils.hasKey(itemStack, SCPNBT.TYPE) &&
                NBTUtils.getString(itemStack, SCPNBT.TYPE).equals(SCPNBT.GRENADE_TYPE);
        event.setCancelled(cancelled);
    }

}
