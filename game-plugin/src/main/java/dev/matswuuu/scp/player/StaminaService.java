package dev.matswuuu.scp.player;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.util.NBTUtils;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Set;

public class StaminaService implements PlayerGameLifecycle {

    private static final Set<Material> DISABLED = Set.of(Material.VINE, Material.LADDER);

    private void updateStamina(SCPSessionPlayer scpPlayer, int stamina) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.UNLIMITED_STAMINA)) {
            scpPlayer.setStamina(SCPPlayer.MAX_STAMINA);
            return;
        }

        var playerStamina = Math.clamp(scpPlayer.getStamina() + stamina, 0, SCPPlayer.MAX_STAMINA);
        scpPlayer.setStamina(playerStamina);
    }

    public void regainStamina(SCPSessionPlayer scpPlayer, int stamina) {
        var player = scpPlayer.getPlayer();
        if (player == null || player.isSprinting()) return;
        if (scpPlayer.getStateMap().containsKey(PlayerState.SCP_106_CORROSION)) {
            return;
        }
        updateStamina(scpPlayer, stamina);
    }

    public void retrieveStamina(SCPSessionPlayer scpPlayer, int stamina) {
        updateStamina(scpPlayer, -stamina);
    }

    private void syncStamina(SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        if (player == null) return;
        NBTUtils.setInt(player, SCPNBT.STAMINA, scpPlayer.getStamina());
    }

    public void onPlayerMove(PlayerMoveEvent event) {
        var player = event.getPlayer();
        if (!player.isSprinting()) return;

        var from = event.getFrom();
        var to = event.getTo();
        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        if (!scpPlayer.isAlive()) return;

        retrieveStamina(scpPlayer, 2);
    }

    public void onPlayerClimb(PlayerMoveEvent event) {
        var player = event.getPlayer();
        var block = player.getLocation().getBlock();
        if (!DISABLED.contains(block.getType())) return;

        var to = event.getTo();
        var from = event.getFrom();
        if (to.getY() > from.getY()) {
            var newTo = from.clone();
            newTo.setYaw(to.getYaw());
            newTo.setPitch(to.getPitch());
            event.setTo(newTo);
        }
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(PlayerMoveEvent.class, this::onPlayerMove);
        context.subscribe(PlayerMoveEvent.class, this::onPlayerClimb);

        for (var player : arena.getSCPPlayers()) {
            player.setStamina(SCPPlayer.MAX_STAMINA);
        }
    }

    @Override
    public void onPlayerJoin(SCPSessionPlayer player, GameSCPArena arena) {
        player.setStamina(SCPPlayer.MAX_STAMINA);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var player : arena.getSCPPlayers()) {
            player.setStamina(SCPPlayer.MAX_STAMINA);
        }

        arena.getContext().every(20, _ -> {
            for (var player : arena.getSCPPlayers()) {
                regainStamina(player, 16);
                syncStamina(player);
            }
        });
    }

}
