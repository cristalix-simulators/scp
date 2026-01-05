package dev.matswuuu.scp.lobby.cosmetics;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.cosmetics.configuration.CosmeticsConfiguration;
import dev.matswuuu.scp.plugin.cosmetics.configuration.LootBoxProperties;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.structure.data.Structure;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import gg.cristalix.wada.math.V3;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LootBoxService {

    GameWorldService gameWorldService;
    CosmeticsLootBoxMenu lootBoxMenu;
    CosmeticsConfiguration cosmeticsConfiguration;
    Wada wada;

    private void spawnEntity(LootBoxProperties caseProperties, Location location) {
        var entity = location.getWorld().spawn(location, ArmorStand.class);
        entity.setInvulnerable(true);
        entity.setGravity(false);
        entity.setCanTick(false);
        entity.setVisible(false);
        var model = caseProperties.getModel();
        entity.setHelmet(model.getItemStack());
    }

    private void spawnWorldText(LootBoxProperties caseProperties, Location location) {
        var size = caseProperties.getSize();
        var worldText = WorldText.builder()
                .location(location.clone().add(0, size.getY() + 1, 0))
                .text(caseProperties.getTitle())
                .lookAtPlayerX(false)
                .lookAtPlayerY(false)
                .backgroundColor(Palette.BLACK_62)
                .scale(2.5)
                .build();
        wada.getWorldTextManager().add(worldText);
    }

    private void spawnStructure(LootBoxProperties caseProperties, Location location) {
        var size = caseProperties.getSize();
        var structure = Structure.builder()
                .location(location.clone().add(0, size.getY() / 2, 0))
                .size(new V3(size.getX(), size.getY(), size.getZ()))
                .label(SCPi18n.SCP_LOBBY_LOOT_CASE_OPEN)
                .alignYawToPlayer(true)
                .onPlayerInteract((player, button, _) -> {
                    if (button == MouseButton.RIGHT) {
                        var gamePlayer = player.<SCPGamePlayer>getBungeePlayer();
                        lootBoxMenu.open(caseProperties, gamePlayer);
                    }
                })
                .build();
        wada.getStructureManager().add(structure);
    }

    @PostConstruct
    public void init() {
        for (var lootBoxProperties : cosmeticsConfiguration.getLootBoxes()) {
            var location = gameWorldService.getUniquePointLocation(lootBoxProperties.getLocation());
            location.getBlock().setType(Material.BARRIER);
            spawnEntity(lootBoxProperties, location);
            spawnWorldText(lootBoxProperties, location);
            spawnStructure(lootBoxProperties, location);
        }
    }

}
