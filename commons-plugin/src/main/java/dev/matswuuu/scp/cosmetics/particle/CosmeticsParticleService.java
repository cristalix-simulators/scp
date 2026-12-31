package dev.matswuuu.scp.cosmetics.particle;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.ParticleProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsService;

import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsAddPayload;
import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsRemovePayload;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.wada.util.WadaUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class CosmeticsParticleService {

    private final Map<UUID, ParticleProperties> handledPlayers = new HashMap<>();
    private final CosmeticsService cosmeticsService;
    private final MessageService messageService;

    public CosmeticsParticleService(CosmeticsService cosmeticsService,
                                    MessageService messageService) {
        this.cosmeticsService = cosmeticsService;
        this.messageService = messageService;
    }

    private void send(Player player, int entityId, ParticleProperties properties) {
        var particles = properties.getParticles();
        var payload = new ParticleCosmeticsAddPayload(entityId, particles);
        messageService.send(player, SCPChannel.COSMETICS_PARTICLES_ADD, payload);
    }

    private void remove(Collection<Player> players, int entityId) {
        var payload = new ParticleCosmeticsRemovePayload(entityId);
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
        Player player = scpPlayer.getPlayer();
        if (player == null) return;
        var entityId = player.getEntityId();
        var players = WadaUtil.UUIDToPlayersCollection(handledPlayers.keySet());
        remove(players, entityId);
    }

}
