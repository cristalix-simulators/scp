package dev.matswuuu.scp.map.item.holder;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.structure.ItemHolderStructure;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderRemovePayload;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderSpawnPayload;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderUpdatePayload;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.CooldownUtils;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.structure.data.Structure;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemHolderService implements GameLifecycle {

    ItemService itemService;
    MessageService messageService;
    ConfigSupplier<MapConfig> mapConfig;
    ItemLimitService itemLimitService;

    private void createHolder(ItemHolderStructure structure) {
        var location = structure.getBlockLocation();
        Block structureBlock = location.getBlock();
        if (structureBlock.getType() != Material.AIR) {
            log.warn("Can not spawn ItemHolder in solid block. structurePos={}", structure.getPos());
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
            log.warn("ItemHolder structure is placed in air. structurePos={}", structure.getPos());
            return;
        }

        var interactableStructure = Structure.builder()
                .location(location)
                .label(SCPi18n.SCP_GAME_ITEM_HOLDER_TAKE)
                .centerLabelText(true)
                .alignYawToPlayer(true)
                .onPlayerInteract((player, button, _) -> {
                    if (button != MouseButton.RIGHT) return;

                    var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
                    if (!GameUtil.isHumanOr(scpPlayer, "scp-035")) return;

                    takeItem(scpPlayer, structure);
                })
                .build();
        Wada.get().getStructureManager().add(interactableStructure);
        structure.setInteractableStructure(interactableStructure);
    }

    private ItemHolderData buildHolderData(ItemHolderStructure structure) {
        var location = structure.getLocation();
        var itemName = structure.getItemName();
        var itemStack = itemService.getItemStack(itemName);
        return new ItemHolderData(location.toVector(), itemStack, structure.getAmount());
    }

    private void updateHolderEntity(ItemHolderStructure structure) {
        var arena = (GameSCPArena) structure.getArena();
        var players = arena.getPlayers();
        var pos = GameUtil.pos(structure.getLocation());
        var amount = structure.getAmount();

        if (amount > 0) {
            var payload = new ItemHolderUpdatePayload(pos, structure.getAmount());
            messageService.send(players, SCPChannel.ITEM_HOLDER_UPDATE, payload);
        } else {
            var interactableStructure = structure.getInteractableStructure();
            Wada.get().getStructureManager().remove(interactableStructure);
            var payload = new ItemHolderRemovePayload(pos);
            messageService.send(players, SCPChannel.ITEM_HOLDER_REMOVE, payload);
        }
    }

    private void takeItem(SCPSessionPlayer scpPlayer, ItemHolderStructure structure) {
        var cooldownTime = mapConfig.get().getItemHolder().getTakeCooldown().toMillis();
        CooldownUtils.execute(scpPlayer.getPlayer().getName(), "item-holder", () -> {
            var itemName = structure.getItemName();
            var amount = structure.getAmount();
            var takeAmount = Math.min(mapConfig.get().getItemHolder().getItemsPerTake(itemName), amount);
            if (takeAmount == 0) return;

            var itemStack = itemService.getItemStack(itemName);
            itemStack.setAmount(takeAmount);

            var player = scpPlayer.getPlayer();
            var leftover = itemLimitService.addItem(player, itemStack, true);
            var added = takeAmount - leftover.getAmount();
            if (added == 0) return;

            structure.setAmount(amount - added);

            HudUtil.useItem(player, itemStack, SCPi18n.SCP_GAME_ITEM_HOLDER_COOLDOWN, cooldownTime);
            updateHolderEntity(structure);
        }, cooldownTime, TimeUnit.MILLISECONDS);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        var holders = map.getStructures(ItemHolderStructure.class);

        for (var holder : holders) {
            createHolder(holder);
        }
    }

    public void sendHolders(GameSCPArena arena, Player player) {
        var map = arena.getGameMap();
        var holders = map.getStructures(ItemHolderStructure.class);

        var entities = new HashSet<ItemHolderData>();
        for (var holder : holders) {
            entities.add(buildHolderData(holder));
        }

        var payload = new ItemHolderSpawnPayload(entities);
        messageService.send(player, SCPChannel.ITEM_HOLDER_SPAWN, payload);
    }

}
