package dev.matswuuu.scp.player;

import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.resourcepack.ResourcePackService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.*;

public class SCPPlayerInitializer {

    private final List<KeyBinding> keyBindings = new ArrayList<>();
    @Getter
    private final String bindCategory = "SCP";
    private final ResourcePackService resourcePackService;
    private final LobbyPlayerService playerService;
    private final CosmeticsService cosmeticsService;

    public SCPPlayerInitializer(ResourcePackService resourcePackService,
                                LobbyPlayerService playerService,
                                CosmeticsService cosmeticsService) {
        this.resourcePackService = resourcePackService;
        this.playerService = playerService;
        this.cosmeticsService = cosmeticsService;
    }

    public void addKeyBindings(KeyBinding... keyBindings) {
        this.keyBindings.addAll(Arrays.asList(keyBindings));
    }

    public void initializeData(SCPGamePlayer gamePlayer) {

    }

    public void initializePlayer(SCPGamePlayer gamePlayer) {
        Player player = gamePlayer.getPlayer();
        player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        player.setFoodLevel(20);
        player.setGameMode(GameMode.ADVENTURE);

        resourcePackService.setResourcePack(player);
        playerService.updateHud(gamePlayer);
        
        Wada.get().getKeyBindingManager().add(player, keyBindings);
    }

    public void initializeMods(SCPGamePlayer gamePlayer) {
        var selected = gamePlayer.getCosmetics().getSelected();
        for (var itemName : selected.values()) {
            cosmeticsService.equipItem(gamePlayer, itemName);
        }
    }

}
