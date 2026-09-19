package dev.matswuuu.scp.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.player.SCPPlayer;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.EntityItem;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftItem;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.display.messages.MovementInput;
import ru.cristalix.core.multiarena.Arena;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

@UtilityClass
public class GameUtil {

    public boolean isHuman(SCPPlayer scpPlayer) {
        var playerRole = scpPlayer.getRole().getGroup();
        return playerRole.equals(GameClass.MTF) || playerRole.equals(GameClass.CHAOS);
    }

    public boolean isHumanOr(SCPSessionPlayer scpPlayer, String... roles) {
        var listRoles = Arrays.asList(roles);
        return (listRoles.contains(scpPlayer.getRole().getName()) || GameUtil.isHuman(scpPlayer)) &&
                scpPlayer.isAlive();
    }

    public boolean isHumanOr343(SCPSessionPlayer scpPlayer) {
        return isHumanOr(scpPlayer, "scp-343");
    }

    public boolean isAlive(Player player) {
        return player != null &&
                player.isOnline() &&
                !player.isDead() &&
                player.getGameMode() != GameMode.SPECTATOR;
    }

    public MovementInput getMovementInput(Collection<Role.Movement> disableMovements) {
        return MovementInput.builder()
                .allowForward(!disableMovements.contains(Role.Movement.FORWARD))
                .allowBackwards(!disableMovements.contains(Role.Movement.BACKWARDS))
                .allowLeft(!disableMovements.contains(Role.Movement.LEFT))
                .allowRight(!disableMovements.contains(Role.Movement.RIGHT))
                .allowJumps(!disableMovements.contains(Role.Movement.JUMP))
                .allowShift(!disableMovements.contains(Role.Movement.SHIFT))
                .allowSprint(!disableMovements.contains(Role.Movement.SPRINT))
                .build();
    }

    public Collection<Player> getNearbyPlayers(Location location, double radius, Predicate<SCPSessionPlayer> predicate) {
        var world = location.getWorld();
        return world.getNearbyEntitiesByType(Player.class, location, radius, radius, radius, entity -> {
            if (entity.getGameMode() == GameMode.SPECTATOR) return false;

            var nearbyPlayer = entity.<SCPSessionPlayer>getBungeePlayer();
            return nearbyPlayer != null && predicate.test(nearbyPlayer);
        });
    }

    public Collection<Player> getNearbyHumans(Location location, double radius, Predicate<SCPSessionPlayer> predicate) {
        return getNearbyPlayers(location, radius, scpPlayer -> isHuman(scpPlayer) && predicate.test(scpPlayer));
    }

    public Collection<Player> getNearbyHumans(Location location, double radius) {
        return getNearbyHumans(location, radius, _ -> true);
    }

    public Collection<SCPSessionPlayer> getPlayersInCone(GameSCPArena arena, Player source, double radius) {
        var angle = 60;
        var sourceId = source.getUniqueId();
        var sourceLocation = source.getLocation();
        var squaredRadius = radius * radius;

        var players = new HashSet<SCPSessionPlayer>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            if (scpPlayer.getId().equals(sourceId)) continue;
            var player = scpPlayer.getPlayer();
            if (player.getLocation().distanceSquared(sourceLocation) > squaredRadius) continue;
            if (!player.hasLineOfSight(source)) continue;

            var target = sourceLocation.toVector();
            var start = player.getEyeLocation().getDirection().normalize();
            var vector = target.subtract(player.getLocation().toVector()).normalize();
            if (Math.toDegrees(vector.angle(start)) > angle) continue;

            players.add(scpPlayer);
        }
        return players;
    }

    public void glow(Player player, Entity target, long millis) {
        millis = Math.min(millis, Duration.ofHours(1).toMillis());
        new ModTransfer()
                .writeInt(target.getEntityId())
                .writeLong(millis)
                .send(SCPChannel.GLOW, player);
    }

    public void showPlayers(Plugin plugin, Arena arena, Player player) {
        for (var p : arena.getPlayers()) {
            p.showPlayer(plugin, player);
            player.showPlayer(plugin, p);
        }
    }

    public void hidePlayers(Plugin plugin, Arena arena, Player player) {
        for (var p : arena.getPlayers()) {
            p.hidePlayer(plugin, player);
            player.hidePlayer(plugin, p);
        }
    }

    public List<SCPSessionPlayer> getAlive(GameSCPArena arena, String group) {
        return getAllPlayers(arena).stream()
                .filter(SCPSessionPlayer::isAlive)
                .filter(p -> p.getRole().getGroup().equals(group))
                .toList();
    }

    public Multimap<String, SCPSessionPlayer> getAlive(GameSCPArena arena) {
        var multimap = HashMultimap.<String, SCPSessionPlayer>create();
        for (var player : getAllPlayers(arena)) {
            if (!player.isAlive()) continue;
            var group = player.getRole().getGroup();
            multimap.put(group, player);
        }
        return multimap;
    }

    public List<SCPSessionPlayer> getDead(GameSCPArena arena, String group) {
        return getAllPlayers(arena).stream()
                .filter(p -> !p.isAlive())
                .filter(p -> p.getRole().getGroup().equals(group))
                .toList();
    }

    public Collection<SCPSessionPlayer> getAllPlayers(GameSCPArena arena) {
        var players = new HashSet<>(arena.getSCPPlayers());
        players.addAll(arena.getNpcPlayers());
        return players;
    }

    public void dropItem(Player player, ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR) return;
        if (!NBTUtils.getBoolean(itemStack, SCPNBT.CAN_BE_DROPPED, true)) return;

        var location = player.getLocation();
        var world = WorldUtil.getNMSWorld(location);
        var entity = new EntityItem(world,
                location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(itemStack));
        entity.pickupDelay = 10;
        var drop = new CraftItem(world.getServer(), entity);

        var dropEvent = new PlayerDropItemEvent(player, drop);
        dropEvent.callEvent();

        if (!dropEvent.isCancelled()) {
            world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        }
    }

    public void dropItems(Player player) {
        var playerInventory = player.getInventory();

        var armor = playerInventory.getArmorContents();
        for (int i = 0; i < armor.length; i++) {
            var stack = armor[i];
            if (stack == null || stack.getType() == Material.AIR) continue;
            if (!NBTUtils.getBoolean(stack, SCPNBT.CAN_BE_DROPPED, true)) continue;
            dropItem(player, stack);
            armor[i] = null;
        }
        playerInventory.setArmorContents(armor);

        var contents = playerInventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            var stack = contents[i];
            if (stack == null || stack.getType() == Material.AIR) continue;
            if (!NBTUtils.getBoolean(stack, SCPNBT.CAN_BE_DROPPED, true)) continue;
            dropItem(player, stack);
            contents[i] = null;
        }
        playerInventory.setContents(contents);

        var offhand = playerInventory.getItemInOffHand();
        if (offhand != null && offhand.getType() != Material.AIR
                && NBTUtils.getBoolean(offhand, SCPNBT.CAN_BE_DROPPED, true)) {
            dropItem(player, offhand);
            playerInventory.setItemInOffHand(null);
        }
    }

    public void dropItems(Location location, Collection<ItemStack> items) {
        var world = WorldUtil.getNMSWorld(location);
        for (var itemStack : items) {
            if (itemStack == null || itemStack.getType() == Material.AIR) continue;

            var entity = new EntityItem(world,
                    location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(itemStack));
            entity.pickupDelay = 10;
            world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        }
    }

    public double[] pos(Location location) {
        return new double[]{location.getX(), location.getY(), location.getZ()};
    }

}
