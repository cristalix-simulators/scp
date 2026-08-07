package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.payload.EquipCosmeticsPayload;
import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipCosmeticsPayloadListener implements PayloadListener<EquipCosmeticsPayload> {

    CosmeticsService cosmeticsService;
    CosmeticsMenu cosmeticsMenu;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_EQUIP;
    }

    @Override
    public void onMessage(Player player, EquipCosmeticsPayload payload) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var itemName = payload.getItemName();
        if (cosmeticsService.getItem(itemName) == null) return;

        cosmeticsService.equipItem(gamePlayer, itemName);
        cosmeticsMenu.update(gamePlayer);
    }

}
