package dev.matswuuu.scp.lobby.lootcase;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.lobby.lootcase.configuration.LootCaseConfiguration;
import dev.matswuuu.scp.lobby.lootcase.configuration.LootCaseProperties;
import dev.matswuuu.sprukkit.game.world.GameWorldConfiguration;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.item.ItemBuilder;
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
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LootCaseService {

    GameWorldService gameWorldService;
    LootCaseConfiguration lootCaseConfiguration;
    Wada wada;

    private void spawnEntity(LootCaseProperties caseProperties, Location location) {
        var entity = location.getWorld().spawn(location, ArmorStand.class);
        entity.setInvulnerable(true);
        entity.setGravity(false);
        entity.setCanTick(false);
        entity.setVisible(false);
        var model = caseProperties.getModel();
        entity.setHelmet(model.getItemStack());
    }

    private void spawnWorldText(LootCaseProperties caseProperties, Location location) {
        var size = caseProperties.getSize();
        var worldText = WorldText.builder()
                .location(location.clone().add(0, size.getY() + 1, 0))
                .text(caseProperties.getTitle())
                .scale(2.5)
                .lookAtPlayerX(false)
                .lookAtPlayerY(false)
                .build();
        wada.getWorldTextManager().add(worldText);
    }

    private void spawnStructure(LootCaseProperties caseProperties, Location location) {
        var size = caseProperties.getSize();
        var structure = Structure.builder()
                .location(location.clone().add(0, size.getY() / 2, 0))
                .size(new V3(size.getX(), size.getY(), size.getZ()))
                .label(SCPi18n.SCP_LOBBY_LOOT_CASE_OPEN)
                .alignYawToPlayer(true)
                .onPlayerInteract((player, button, _) -> {
                    if (button == MouseButton.RIGHT) openMenu(player);
                })
                .build();
        wada.getStructureManager().add(structure);
    }

    @PostConstruct
    public void init() {
        for (var caseProperties : lootCaseConfiguration.getCases()) {
            var location = gameWorldService.getUniquePointLocation(caseProperties.getLocation());
            location.getBlock().setType(Material.BARRIER);
            spawnEntity(caseProperties, location);
            spawnWorldText(caseProperties, location);
            spawnStructure(caseProperties, location);
        }
    }

    private void openMenu(Player player) {

    }

}
