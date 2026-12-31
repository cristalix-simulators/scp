package dev.matswuuu.scp.player.rejoin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.match.MatchResult;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.StatisticsKey;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.util.PlayerUtil;
import dev.matswuuu.scp.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.EntityNpcPlayer;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import net.minecraft.server.v1_12_R1.ItemStack;
import org.apache.commons.codec.digest.DigestUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;
import ru.cristalix.core.multiarena.ArenaStatus;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Заменяет отключившегося игрока Npc-персонажем на время реджойна и
 * раздает инвентарь игрока между Npc, выпадением и возвратом при реджойне.
 */
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DisconnectNpcService implements PlayerGameLifecycle {

    Plugin plugin;
    RejoinService rejoinService;
    GameService gameService;
    GameRoleService roleService;
    ConfigSupplier<RejoinConfig> rejoinConfig;
    IDisplayService displayService;

    Map<UUID, NpcState> npcs = new HashMap<>();

    public DisconnectNpcService(Plugin plugin,
                                RejoinService rejoinService,
                                GameService gameService,
                                GameRoleService roleService,
                                ConfigSupplier<RejoinConfig> rejoinConfig,
                                IDisplayService displayService) {
        this.plugin = plugin;
        this.rejoinService = rejoinService;
        this.gameService = gameService;
        this.roleService = roleService;
        this.rejoinConfig = rejoinConfig;
        this.displayService = displayService;
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(EntityDamageEvent.class, EventPriority.LOWEST, this::onNpcDamage);
        context.subscribe(EntityDamageEvent.class, EventPriority.MONITOR, this::onNpcDamageMonitor);
        context.subscribe(EntityDeathEvent.class, this::onNpcDeath);
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        var player = scpPlayer.getPlayer();
        if (player == null) return;

        if (!shouldSpawnNpc(arena, scpPlayer)) {
            GameUtil.dropItems(player);
            return;
        }
        if (npcs.containsKey(scpPlayer.getId())) return;

        rejoinService.sendRejoin(scpPlayer);

        var location = player.getLocation().clone();
        var role = scpPlayer.getRole();
        var profile = buildProfile(player, role);
        var health = Math.min(player.getHealth(), role.getHealth());

        var world = WorldUtil.getNMSWorld(location);
        var entity = new EntityNpcPlayer(world, profile);
        entity.setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        entity.setDisplayName(player.getName());
        entity.setProfileSupplier(_ -> profile);
        entity.goalSelector.a();
        entity.targetSelector.a();
        entity.getAttributeInstance(GenericAttributes.maxHealth).setValue(role.getHealth());
        entity.setHealth((float) health);

        var inventory = player.getInventory();
        var contents = inventory.getContents().clone();
        var armor = inventory.getArmorContents().clone();
        var offhand = inventory.getItemInOffHand();

        equip(entity, contents, armor, offhand);
        world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

        var entityId = entity.getBukkitEntity().getEntityId();
        var state = new NpcState(arena, scpPlayer, entity, entityId, role.getHealth(), location, contents, armor, offhand);
        npcs.put(scpPlayer.getId(), state);
        scpPlayer.setNpcActive(true);
        arena.addNpcPlayer(scpPlayer);

        var delay = Math.max(1, rejoinConfig.get().getRejoinTime().toMillis() / 50);
        Bukkit.getScheduler().runTaskLater(plugin, () -> expire(scpPlayer, arena), delay);
    }

    @Override
    public void onPlayerJoin(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        var state = npcs.get(scpPlayer.getId());
        if (state == null) return;

        var player = scpPlayer.getPlayer();
        if (player == null) return;

        var health = state.entity.getHealth();
        removeNpc(scpPlayer, arena, state);
        rejoinService.cancelRejoin(scpPlayer.getId());

        // If the player died before disconnecting, keep them dead until the reborn wave
        if (!scpPlayer.isAlive()) {
            player.setGameMode(GameMode.SPECTATOR);
            return;
        }

        // New Bukkit Player entity after re-login has vanilla default attributes
        // (attack damage 1.0, max health 20). Re-apply role values first, otherwise
        // the player deals just 1 damage and the health clamp below is wrong.
        roleService.restoreRoleAttributes(scpPlayer);

        player.setHealth(Math.min(health, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue()));

        var inventory = player.getInventory();
        inventory.setContents(state.contents);
        inventory.setArmorContents(state.armor);
        if (state.offhand != null && state.offhand.getType() != Material.AIR) {
            inventory.setItemInOffHand(state.offhand);
        }
        // Guard against cross-world teleports: the saved NPC location belongs to the
        // arena the player disconnected from. If they rejoined a different arena
        // (stale entry), teleporting would throw them into another world, so only
        // restore the position when the arenas match.
        if (state.arena == arena && locationLoaded(state)) {
            var location = state.location.clone();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;
                player.teleport(location);
            });
        } else {
            log.warn("Skipping rejoin teleport for player {}: saved NPC arena differs from join arena",
                    scpPlayer.getId());
        }

        if (arena.getStatus() == ArenaStatus.STARTED) {
            player.setAllowFlight(false);
            player.setFlying(false);
            player.setNoDamageTicks(0);
            player.setFlySpeed(1);
            // Same movement restrictions as a fresh role init (e.g. SCP-049
            // cannot jump); fall back to fully allowed if role is missing.
            var role = scpPlayer.getRole();
            var movementInput = role == null
                    ? MovementInput.builder()
                            .allowForward(true)
                            .allowBackwards(true)
                            .allowLeft(true)
                            .allowRight(true)
                            .allowJumps(true)
                            .allowShift(true)
                            .allowSprint(true)
                            .build()
                    : GameUtil.getMovementInput(role.getDisableMovements());
            displayService.sendMovementInput(scpPlayer.getId(), movementInput);
            // PlayerJoinArenaDataEventListener returns early for rejoined players,
            // so re-send what fresh joins get on game start: key bindings,
            // tab state and the game-started mod channel.
            gameService.sendRejoinData(arena, player);
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        var iterator = npcs.values().iterator();
        while (iterator.hasNext()) {
            var state = iterator.next();
            if (state.arena != arena) continue;

            iterator.remove();
            removeEntity(state.entity);
            state.scpPlayer.setNpcActive(false);
            arena.removeNpcPlayer(state.scpPlayer);
        }
    }

    private boolean shouldSpawnNpc(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        if (arena.getStatus() != ArenaStatus.STARTED) return false;
        if (arena.isEnded()) return false;
        return scpPlayer.getRole() != null;
    }

    private void expire(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        var state = npcs.get(scpPlayer.getId());
        if (state == null) return;
        if (Bukkit.getPlayer(scpPlayer.getId()) != null) return;

        GameUtil.dropItems(state.location, droppableItems(state));
        removeNpc(scpPlayer, arena, state);
        rejoinService.cancelRejoin(scpPlayer.getId());

        if (scpPlayer.getResult() == null) {
            scpPlayer.setResult(MatchResult.QUIT);
            gameService.updateState(arena);
        }
    }

    private void onNpcDamage(EntityDamageEvent event) {
        var state = findState(event.getEntity());
        if (state == null) return;

        SCPPlayer damager = null;
        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            var damagerEntity = damageByEntityEvent.getDamager();
            if (damagerEntity instanceof Player player) {
                damager = player.getBungeePlayer();
            }
        }

        if (!canDamage(state.scpPlayer, damager)) {
            event.setCancelled(true);
        }
    }

    private void onNpcDamageMonitor(EntityDamageEvent event) {
        if (event.isCancelled()) return;

        var state = findState(event.getEntity());
        if (state == null) return;

        var damage = (long) event.getFinalDamage();
        state.scpPlayer.addStatistics(StatisticsKey.RECEIVED_DAMAGE, damage);

        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent
                && damageByEntityEvent.getDamager() instanceof Player player) {
            var damager = player.<SCPSessionPlayer>getBungeePlayer();
            if (damager != null) {
                damager.addStatistics(StatisticsKey.DEALT_DAMAGE, damage);
            }
        }
    }

    private void onNpcDeath(EntityDeathEvent event) {
        var state = findState(event.getEntity());
        if (state == null) return;

        event.getDrops().clear();
        event.setDroppedExp(0);

        var scpPlayer = state.scpPlayer;
        var arena = state.arena;
        scpPlayer.addStatistics(StatisticsKey.DEATHS, 1);

        var killer = event.getEntity().getKiller();
        if (killer != null) {
            var killerSession = killer.<SCPSessionPlayer>getBungeePlayer();
            if (killerSession != null) {
                killerSession.addStatistics(StatisticsKey.KILLS, 1);
            }
        }

        GameUtil.dropItems(state.location, droppableItems(state));
        removeNpc(scpPlayer, arena, state);
        rejoinService.cancelRejoin(scpPlayer.getId());

        if (scpPlayer.getResult() == null) {
            scpPlayer.setResult(MatchResult.QUIT);
            gameService.updateState(arena);
        }
    }

    private boolean canDamage(SCPSessionPlayer target, SCPPlayer damager) {
        if (target.getStateMap().containsKey(PlayerState.INVULNERABLE)) return false;
        if (damager == null) return true; // Damager - server

        var targetPlayer = target.getPlayer();
        if (targetPlayer != null && NBTUtils.getBoolean(targetPlayer, SCPNBT.INVULNERABLE)) return false;

        var targetGroup = target.getRole().getGroup();
        var damagerGroup = damager.getRole().getGroup();
        if (targetGroup.equals(damagerGroup)) return false;

        var tied = target.getStateMap().containsKey(PlayerState.TIED);
        var owner = target.<UUID>getMetadata(SCPNBT.TIED_DATA);
        return damagerGroup.equals(GameClass.SCP) ||
                (!tied || (owner != null && owner.equals(damager.getId())));
    }

    private List<org.bukkit.inventory.ItemStack> droppableItems(NpcState state) {
        var items = new java.util.ArrayList<org.bukkit.inventory.ItemStack>();
        for (var stack : state.contents) {
            addDroppable(items, stack);
        }
        for (var stack : state.armor) {
            addDroppable(items, stack);
        }
        addDroppable(items, state.offhand);
        return items;
    }

    private void addDroppable(Collection<org.bukkit.inventory.ItemStack> items,
                              org.bukkit.inventory.ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return;
        if (!NBTUtils.getBoolean(stack, SCPNBT.CAN_BE_DROPPED)) return;
        items.add(stack);
    }

    private NpcState findState(Entity entity) {
        var entityId = entity.getEntityId();
        for (var state : npcs.values()) {
            if (state.entityId == entityId) return state;
        }
        return null;
    }

    private boolean locationLoaded(NpcState state) {
        var world = state.location.getWorld();
        if (world == null) return false;
        return Bukkit.getWorld(world.getName()) != null;
    }

    private void removeNpc(SCPSessionPlayer scpPlayer, GameSCPArena arena, NpcState state) {
        npcs.remove(scpPlayer.getId());
        removeEntity(state.entity);
        scpPlayer.setNpcActive(false);
        arena.removeNpcPlayer(scpPlayer);
    }

    private void removeEntity(net.minecraft.server.v1_12_R1.Entity entity) {
        if (entity != null && entity.world != null) {
            entity.world.removeEntity(entity);
        }
    }

    private void equip(EntityNpcPlayer entity,
                       org.bukkit.inventory.ItemStack[] contents,
                       org.bukkit.inventory.ItemStack[] armor,
                       org.bukkit.inventory.ItemStack offhand) {
        set(entity, EnumItemSlot.MAINHAND, asNms(contents[0]));
        set(entity, EnumItemSlot.OFFHAND, asNms(offhand));
        set(entity, EnumItemSlot.FEET, asNms(armor[0]));
        set(entity, EnumItemSlot.LEGS, asNms(armor[1]));
        set(entity, EnumItemSlot.CHEST, asNms(armor[2]));
        set(entity, EnumItemSlot.HEAD, asNms(armor[3]));
    }

    private ItemStack asNms(org.bukkit.inventory.ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return null;
        return CraftItemStack.asNMSCopy(stack);
    }

    private void set(EntityNpcPlayer npcPlayer, EnumItemSlot slot, ItemStack stack) {
        if (stack == null) return;
        npcPlayer.setSlot(slot, stack);
    }

    private GameProfile buildProfile(Player player, Role role) {
        var profile = PlayerUtil.getGameProfile(player);
        var model = role.getModel();
        if (model != null && model.path().endsWith(".png")) {
            var url = model.path();
            profile.getProperties().removeAll("skinURL");
            profile.getProperties().removeAll("skinDigest");
            profile.getProperties().put("skinURL", new Property("skinURL", url));
            profile.getProperties().put("skinDigest", new Property("skinDigest", DigestUtils.sha1Hex(url)));
        }
        return profile;
    }

    @Getter
    @RequiredArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    static class NpcState {
        GameSCPArena arena;
        SCPSessionPlayer scpPlayer;
        net.minecraft.server.v1_12_R1.EntityNpcPlayer entity;
        int entityId;
        double maxHealth;
        Location location;
        org.bukkit.inventory.ItemStack[] contents;
        org.bukkit.inventory.ItemStack[] armor;
        org.bukkit.inventory.ItemStack offhand;
    }

}
