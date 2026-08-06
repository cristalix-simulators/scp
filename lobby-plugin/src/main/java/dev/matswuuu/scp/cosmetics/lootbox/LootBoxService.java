package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.cosmetics.config.LootBoxProperties;
import dev.matswuuu.world.BaseWorld;
import dev.matswuuu.world.WorldPoint;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.structure.data.Structure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import gg.cristalix.wada.math.V3;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;

public class LootBoxService {

    private final BaseWorld map;
    private final CosmeticsLootBoxMenu lootBoxMenu;
    private final ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    public LootBoxService(BaseWorld map,
                          CosmeticsLootBoxMenu lootBoxMenu,
                          ConfigSupplier<CosmeticsConfig> cosmeticsConfig) {
        this.map = map;
        this.lootBoxMenu = lootBoxMenu;
        this.cosmeticsConfig = cosmeticsConfig;
        init();
    }

    private void spawnEntity(LootBoxProperties lootBoxProperties, Location location) {
        var entity = location.getWorld().spawn(location, ArmorStand.class);
        entity.setInvulnerable(true);
        entity.setGravity(false);
        entity.setCanTick(false);
        entity.setVisible(false);
        entity.setMarker(true);
        var model = lootBoxProperties.getModel();
        entity.setHelmet(model.getItemStack());
    }

    private void spawnWorldText(LootBoxProperties lootBoxProperties, Location location) {
        var size = lootBoxProperties.getSize();
        var worldText = WorldText.builder()
                .location(location.clone().add(0, size.getY() + 1, 0))
                .text(lootBoxProperties.getTitle())
                .lookAtPlayerX(false)
                .lookAtPlayerY(false)
                .backgroundColor(Palette.BLACK_62)
                .scale(2.5)
                .build();
        Wada.get().getWorldTextManager().add(worldText);
    }

    private void spawnStructure(String id, LootBoxProperties lootBoxProperties, Location location) {
        var size = lootBoxProperties.getSize();
        var structure = Structure.builder()
                .location(location.clone().add(0, size.getY() / 2, 0))
                .size(new V3(size.getX(), size.getY(), size.getZ()))
                .label(SCPi18n.SCP_LOBBY_LOOT_CASE_OPEN)
                .alignYawToPlayer(true)
                .onPlayerInteract((player, button, _) -> {
                    if (button == MouseButton.RIGHT) {
                        var gamePlayer = player.<SCPGamePlayer>getBungeePlayer();
                        lootBoxMenu.open(gamePlayer, id, lootBoxProperties);
                    }
                })
                .build();
        Wada.get().getStructureManager().add(structure);
    }

    public void init() {
        for (var e : cosmeticsConfig.get().getLootBoxes().entrySet()) {
            var id = e.getKey();
            var lootBoxProperties = e.getValue();
            WorldPoint point = map.requirePoint(lootBoxProperties.getLocation());
            var location = point.getAdjustedLocation();
            location.getBlock().setType(Material.BARRIER);
            spawnEntity(lootBoxProperties, location);
            spawnWorldText(lootBoxProperties, location);
            spawnStructure(id, lootBoxProperties, location);
        }
    }

    public LootBoxProperties getLootBoxProperties(String id) {
        return cosmeticsConfig.get().getLootBoxes().get(id);
    }

}
