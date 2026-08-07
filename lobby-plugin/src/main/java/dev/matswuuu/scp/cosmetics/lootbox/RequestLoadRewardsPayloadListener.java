package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.cosmetics.payload.lootbox.RequestLoadRewardsPayload;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RequestLoadRewardsPayloadListener
        implements PayloadListener<RequestLoadRewardsPayload> {

    LootBoxService lootBoxService;
    CosmeticsLootBoxMenu lootBoxMenu;

    @Override
    public @NotNull String getChannel() {
        return SCPChannel.COSMETICS_LOOT_BOX_REQUEST_LOAD;
    }

    @Override
    public void onMessage(Player player, RequestLoadRewardsPayload payload) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var lootBoxId = payload.getId();
        var loadedCount = payload.getLoadedCount();
        var lootBoxProperties = lootBoxService.getLootBoxProperties(lootBoxId);
        if (lootBoxProperties == null) return;

        var rewardsCount = lootBoxProperties.getRewards().size();
        if (loadedCount < 0 || loadedCount >= rewardsCount) return;

        lootBoxMenu.loadRewards(gamePlayer, lootBoxProperties, loadedCount);
    }

}
