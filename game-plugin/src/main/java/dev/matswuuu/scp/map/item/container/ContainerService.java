package dev.matswuuu.scp.map.item.container;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.map.structure.ContainerStructure;
import dev.matswuuu.scp.map.permission.ObjectPermissionService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.CollectionRandomUtils;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.common.item.ItemBuilder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ContainerService implements GameLifecycle {

    ItemStack containerItem = ItemBuilder.of(Material.CLAY_BALL)
            .nbt("scp", "container")
            .build();

    GameSCPMapService gameMapService;
    ItemService itemService;
    ObjectPermissionService permissionService;
    ItemLimitService itemLimitService;

    private ArmorStand spawnEntity(Location location) {
        var mid = location.clone().add(0.5, 0, 0.5);
        return location.getWorld().spawn(mid, ArmorStand.class, entity -> {
            entity.setVisible(false);
            entity.setGravity(false);
            entity.setCanTick(false);
            entity.setCanMove(false);
            NBTUtils.setBoolean(entity, SCPNBT.INVULNERABLE, true);
        });
    }

    private void spawnContainer(ContainerStructure structure, String itemId) {
        var location = structure.getBlockLocation();
        Block structureBlock = structure.getBlock();
        if (structureBlock.getType() != Material.AIR) {
            log.warn("Can not spawn container in solid block. structurePos={}", structure.getPos());
            return;
        }

        structureBlock.setType(Material.BARRIER);

        World world = location.getWorld();
        int blockX = location.getBlockX();
        int blockY = location.getBlockY();
        int blockZ = location.getBlockZ();
        boolean solid = false;
        while (blockY > 0) {
            Block block = world.getBlockAt(blockX, blockY--, blockZ);
            if (block.getType() != Material.AIR) {
                solid = true;
                break;
            }
        }

        if (!solid) {
            log.warn("Container structure is placed in air. structurePos={}", structure.getPos());
            return;
        }

        var containerEntity = spawnEntity(location);
        containerEntity.setHelmet(containerItem);

        var itemEntity = spawnEntity(location);
        var item = itemService.getItemStack(itemId);
        itemEntity.setHelmet(item);

        structure.setItemId(itemId);
        structure.setContainerEntity(containerEntity);
        structure.setItemEntity(itemEntity);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(PlayerInteractEvent.class, this::onPlayerInteract);

        var map = arena.getGameMap();
        var containers = map.getStructures(ContainerStructure.class);

        var containerItems = map.getContainers();
        var totalItems = containerItems.values().stream().mapToInt(v -> v).sum();
        var randomContainers = CollectionRandomUtils.getRandomElements(containers, totalItems);

        var index = 0;
        for (var e : containerItems.entrySet()) {
            var item = e.getKey();
            for (int i = 0; i < e.getValue(); i++) {
                if (index >= randomContainers.size()) return; // For test

                var container = randomContainers.get(index++);
                spawnContainer(container, item);
            }
        }
    }

    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        handleInteract(scpPlayer, block);
    }

    public void handleInteract(SCPSessionPlayer scpPlayer, Block block) {
        if (!GameUtil.isHumanOr(scpPlayer, "scp-035", "scp-343")) return;
        if (!(gameMapService.getStructure(scpPlayer.getPlayer(), block) instanceof ContainerStructure structure)) return;

        var itemEntity = structure.getItemEntity();
        if (itemEntity == null || itemEntity.isDead() || itemEntity.getHelmet() == null) return;

        var player = scpPlayer.getPlayer();
        if (permissionService.hasEnoughPermission(player, structure)) {
            var itemStack = itemEntity.getHelmet();
            var leftover = itemLimitService.addItem(player, itemStack, true);
            if (leftover.getAmount() < itemStack.getAmount()) {
                var location = itemEntity.getLocation();
                if (leftover.getAmount() > 0) {
                    location.getWorld().dropItemNaturally(location, leftover);
                }
                itemEntity.setHelmet(null);
                itemEntity.remove();
                structure.setItemEntity(null);
            }
        }
    }

}
