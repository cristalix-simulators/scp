package dev.matswuuu.scp.plugin.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerRemoveCosmeticsEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.aura.data.Aura;
import gg.cristalix.wada.component.aura.data.AuraTexture;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRemoveCosmeticsAuraEventListener
        implements BukkitEventListener<PlayerRemoveCosmeticsEvent> {

    Wada wada;

    @Override
    public void onEvent(PlayerRemoveCosmeticsEvent event) {
        if (event.getType() != CosmeticsType.AURA) return;
        var player = event.getPlayer();
        wada.getAuraManager().removeEntityAura(player.getEntityId());
    }

}
