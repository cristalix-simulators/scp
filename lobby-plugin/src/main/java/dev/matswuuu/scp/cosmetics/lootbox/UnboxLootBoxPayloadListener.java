package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxPayload;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UnboxLootBoxPayloadListener implements PayloadListener<UnboxLootBoxPayload> {

    LootBoxService lootBoxService;
    CosmeticsLootBoxMenu lootBoxMenu;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_LOOT_BOX_UNBOX;
    }

    @Override
    public void onMessage(Player player, UnboxLootBoxPayload payload) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var lootBoxId = payload.getLootBoxId();
        var amount = payload.getAmount();
        var lootBoxProperties = lootBoxService.getLootBoxProperties(lootBoxId);
        if (lootBoxProperties == null) return;

        var priceMap = lootBoxProperties.getPriceMap();
        if (amount < 1 || !priceMap.containsKey(amount)) return;

        lootBoxMenu.unbox(gamePlayer, lootBoxId, lootBoxProperties, amount);
    }

}
