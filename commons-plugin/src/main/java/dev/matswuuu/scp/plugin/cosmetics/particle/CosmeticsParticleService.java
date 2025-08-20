package dev.matswuuu.scp.plugin.cosmetics.particle;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.ParticleProperties;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.plugin.cosmetics.particle.payload.JsonParticleCosmeticsAddPayload;
import dev.matswuuu.scp.plugin.cosmetics.particle.payload.JsonParticleCosmeticsRemovePayload;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import gg.cristalix.wada.util.WadaUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CosmeticsParticleService {

    Map<UUID, ParticleProperties> handledPlayers = new HashMap<>();
    CosmeticsService cosmeticsService;
    MessageService messageService;

    private void send(Player player, int entityId, ParticleProperties properties) {
        var particles = properties.getParticles();
        var payload = new JsonParticleCosmeticsAddPayload(entityId, particles);
        messageService.send(player, SCPChannel.COSMETICS_PARTICLES_ADD, payload);
    }

    private void remove(Collection<Player> players, int entityId) {
        var payload = new JsonParticleCosmeticsRemovePayload(entityId);
        messageService.send(players, SCPChannel.COSMETICS_PARTICLES_REMOVE, payload);
    }

    public void addPlayer(SCPPlayer scpPlayer) {
        var itemName = scpPlayer.getCosmetics().getSelected().get(CosmeticsType.PARTICLE);
        if (itemName == null) return;

        var properties = cosmeticsService.<ParticleProperties>getCosmeticsProperties(CosmeticsType.PARTICLE, itemName);
        if (properties == null) {
            throw new IllegalStateException("No particle properties found for %s".formatted(itemName));
        }

        var player = scpPlayer.getPlayer();
        send(player, player.getEntityId(), properties);

        var world = player.getWorld();
        handledPlayers.entrySet().removeIf(e -> {
            var p = Bukkit.getPlayer(e.getKey());
            if (p == null) return true;
            if (!p.getWorld().equals(world)) return false;

            send(p, player.getEntityId(), properties);
            send(player, p.getEntityId(), e.getValue());
            return false;
        });

        handledPlayers.put(scpPlayer.getId(), properties);
    }

    public void removePlayer(SCPPlayer scpPlayer) {
        handledPlayers.remove(scpPlayer.getId());
        var entityId = scpPlayer.getPlayer().getEntityId();
        var players = WadaUtil.UUIDToPlayersCollection(handledPlayers.keySet());
        remove(players, entityId);
    }

}
