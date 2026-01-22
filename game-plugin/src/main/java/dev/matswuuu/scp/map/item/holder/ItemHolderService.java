package dev.matswuuu.scp.map.item.holder;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.map.structure.ItemHolderStructure;
import dev.matswuuu.scp.map.item.holder.configuration.ItemHolderConfiguration;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderRemovePayload;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderSpawnPayload;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderUpdatePayload;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.structure.data.Structure;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemHolderService implements GameLifecycle {

    ItemService itemService;
    MessageService messageService;
    CooldownService cooldownService;
    Wada wada;
    ItemHolderConfiguration holderConfiguration;

    private ItemHolderData spawnHolder(ItemHolderStructure structure) {
        var location = structure.getLocation();
        var blockLocation = structure.getBlockLocation();
        blockLocation.getBlock().setType(Material.BARRIER);

        var interactableStructure = Structure.builder()
                .location(blockLocation)
                .label(SCPi18n.SCP_GAME_ITEM_HOLDER_TAKE)
                .centerLabelText(true)
                .alignYawToPlayer(true)
                .onPlayerInteract((player, button, _) -> {
                    if (button != MouseButton.RIGHT) return;

                    var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
                    if (!GameUtil.isHumanOr(scpPlayer, "scp-035")) return;

                    takeItem(scpPlayer, structure);
                })
                .build();
        wada.getStructureManager().add(interactableStructure);
        structure.setInteractableStructure(interactableStructure);

        var itemName = structure.getItemName();
        var itemStack = itemService.getItemStack(itemName);
        return new ItemHolderData(location.toVector(), itemStack, structure.getAmount());
    }

    private void updateHolderEntity(ItemHolderStructure structure) {
        var arena = (GameSCPArena) structure.getArena();
        var players = arena.getPlayers();
        var pos = structure.getLocation().toVector();
        var amount = structure.getAmount();

        if (amount > 0) {
            var payload = new ItemHolderUpdatePayload(pos, structure.getAmount());
            messageService.send(players, SCPChannel.ITEM_HOLDER_UPDATE, payload);
        } else {
            var interactableStructure = structure.getInteractableStructure();
            wada.getStructureManager().remove(interactableStructure);
            var payload = new ItemHolderRemovePayload(pos);
            messageService.send(players, SCPChannel.ITEM_HOLDER_REMOVE, payload);
        }
    }

    private void takeItem(SCPSessionPlayer scpPlayer, ItemHolderStructure structure) {
        var cooldownTime = holderConfiguration.getTakeCooldown().toMillis();
        cooldownService.cacheExecute(scpPlayer, "item-holder", () -> {
            var itemName = structure.getItemName();
            var amount = structure.getAmount();
            var takeAmount = Math.min(holderConfiguration.getItemsPerTake(itemName), amount);
            if (takeAmount == 0) return;

            structure.setAmount(amount - takeAmount);

            var itemStack = itemService.getItemStack(itemName);
            itemStack.setAmount(takeAmount);

            var player = scpPlayer.getPlayer();
            HudUtil.useItem(player, itemStack, SCPi18n.SCP_GAME_ITEM_HOLDER_COOLDOWN, cooldownTime);
            player.getInventory().addItem(itemStack);

            updateHolderEntity(structure);
        }, cooldownTime, TimeUnit.MILLISECONDS);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        var holders = map.getStructures(ItemHolderStructure.class);

        var entities = new HashSet<ItemHolderData>();
        for (var holder : holders) {
            var data = spawnHolder(holder);
            System.out.println(data.pos());
            entities.add(data);
        }

        var players = arena.getPlayers();
        var payload = new ItemHolderSpawnPayload(entities);
        messageService.send(players, SCPChannel.ITEM_HOLDER_SPAWN, payload);
    }

}
