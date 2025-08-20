package dev.matswuuu.scp.cosmetics.particle;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.texture.TextureData;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.CubeParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CosmeticsParticleService implements Manager {

    Map<Integer, ParticleData> particleMap = new HashMap<>();

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        val zone = new CubeParticleZone(new V3(0.3, 0.3, 0.3));
        WorldContext.add(particleSystem);

        Enginex.registerEvent(GameTickPre.class, event -> {
            val world = Enginex.getWorld();
            for (val e : particleMap.entrySet()) {
                val entityId = e.getKey();
                var entity = world.getEntity(entityId);

                val player = Enginex.getPlayer();
                if (entityId == player.getEntityId()) entity = player;
                if (entity == null) continue;

                val pos = EntityUtil.getEntityV3(entity).add(0, 0.3, 0);
                val particleData = e.getValue();
                particleSystem.spawnParticles(particleData, zone, pos, 1);
            }
        });
    }

    public void addParticle(int entityId, Set<String> particleNames) {
        val particles = particleNames.stream()
                .map(ParticleTextures::getByName)
                .toArray(TextureData[]::new);
        val particleData = ParticleData.builder()
                .size(new StableDoubleValue(0.3))
                .sizeCurve(
                        Curve.builder()
                                .addPoint(0, 0.3)
                                .addPoint(0.2, 1)
                                .addPoint(1, 0)
                                .build()
                )
                .rotationZ(new RandomDoubleValue(0, 360))
                .rotationZVelocity(new RandomDoubleValue(-2, 2))
                .rotationZVelocityCurve(
                        Curve.builder()
                                .addPoint(0, 1)
                                .addPoint(0.5, -1)
                                .addPoint(1, 1)
                                .build()
                )

                .velocity(new RandomDoubleValue(-0.01, 0.01))
                .lookAtPlayer(true)
                .lifeTicks(new RandomIntValue(30, 40))
                .textureStorage(new RandomTexture(particles))
                .build();
        particleMap.put(entityId, particleData);
    }

    public void removeParticle(int entityId) {
        particleMap.remove(entityId);
    }

}
