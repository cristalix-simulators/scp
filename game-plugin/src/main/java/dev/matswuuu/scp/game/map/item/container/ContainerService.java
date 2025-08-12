package dev.matswuuu.scp.game.map.item.container;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.map.GameMapService;
import dev.matswuuu.scp.game.map.configuration.structure.ContainerStructure;
import dev.matswuuu.scp.game.map.permission.ObjectPermissionService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.game.util.HashUtil;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.utils.collection.CollectionUtils;
import dev.matswuuu.sprukkit.util.NBTUtils;
import gg.cristalix.wada.common.item.ItemBuilder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ContainerService implements GameLifecycle {

    ItemStack containerItem = ItemBuilder.of(Material.CLAY_BALL)
            .nbt("scp", "container")
            .build();

    GameMapService gameMapService;
    ItemService itemService;
    ObjectPermissionService permissionService;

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
        structure.getBlock().setType(Material.BARRIER);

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
    public void preinitialize(SCPArena arena) {
        var map = arena.getGameMap();
        var containers = map.getStructures(ContainerStructure.class);

        var containerItems = map.getContainers();
        var totalItems = containerItems.values().stream().mapToInt(v -> v).sum();
        var randomContainers = CollectionUtils.getRandomElements(containers, totalItems);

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

    public void handleInteract(SCPSessionPlayer scpPlayer, Block block) {
        if (!GameUtil.isHumanOr(scpPlayer, "scp-035", "scp-343")) return;

        var structure = gameMapService.<ContainerStructure>getStructure(scpPlayer.getPlayer(), block);
        if (structure == null) return;

        var itemEntity = structure.getItemEntity();
        if (itemEntity.isDead()) return;

        var player = scpPlayer.getPlayer();
        if (permissionService.hasEnoughPermission(player, structure)) {
            var itemStack = itemEntity.getHelmet();
            player.getInventory().addItem(itemStack);
            itemEntity.remove();
        }
    }

}
