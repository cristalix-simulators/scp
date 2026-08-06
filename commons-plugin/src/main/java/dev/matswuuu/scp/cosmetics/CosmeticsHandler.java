package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.player.SCPPlayer;

public interface CosmeticsHandler {

    void onEquip(SCPPlayer player, CosmeticsType type, CosmeticsProperties properties);

    void onRemove(SCPPlayer player, CosmeticsType type);

    default void onLeft(SCPPlayer player, CosmeticsType type) {
        onRemove(player, type);
    }

}
