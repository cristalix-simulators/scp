package dev.matswuuu.scp.plugin.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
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
public class PlayerEquipCosmeticsAuraEventListener
        implements BukkitEventListener<PlayerEquipCosmeticsEvent> {

    Wada wada;

    @Override
    public void onEvent(PlayerEquipCosmeticsEvent event) {
        if (event.getType() != CosmeticsType.AURA) return;

        var properties = event.<AuraProperties>getProperties();
        var path = properties.getImagePath();

        var texture = AuraTexture.getByName(path);
        if (texture == null) {
            var hash = DigestUtils.sha256Hex(path);
            texture = AuraTexture.addTexture(path, path, hash);
        }

        var player = event.getPlayer();
        var aura = Aura.builder()
                .texture(texture)
                .entity(player)
                .bindOnlyToPlayer(true)
                .hideOnRiding(true)
                .hideOnElytraFlying(true)
                .build();
        wada.getAuraManager().add(aura);
    }

}
