package dev.matswuuu.scp.cosmetics.handler;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsHandler;
import dev.matswuuu.scp.player.SCPPlayer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.aura.data.Aura;
import gg.cristalix.wada.component.aura.data.AuraTexture;
import org.apache.commons.codec.digest.DigestUtils;
import org.bukkit.entity.Player;

public class AuraCosmeticsHandler implements CosmeticsHandler {

    @Override
    public void onEquip(SCPPlayer player, CosmeticsType type, CosmeticsProperties properties) {
        AuraProperties auraProperties = (AuraProperties) properties;
        String path = auraProperties.getImagePath();

        AuraTexture texture = AuraTexture.getByName(path);
        if (texture == null) {
            String hash = DigestUtils.sha256Hex(path);
            texture = AuraTexture.addTexture(path, path, hash);
        }

        Aura aura = Aura.builder()
                .texture(texture)
                .entity(player.getPlayer())
                .bindOnlyToPlayer(true)
                .hideOnRiding(true)
                .hideOnElytraFlying(true)
                .build();
        Wada.get().getAuraManager().add(aura);
    }

    @Override
    public void onRemove(SCPPlayer player, CosmeticsType type) {
        Player bukkitPlayer = player.getPlayer();
        if (bukkitPlayer == null) return;
        Wada.get().getAuraManager().removeEntityAura(bukkitPlayer.getEntityId());
    }

}
