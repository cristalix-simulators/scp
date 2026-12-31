package dev.matswuuu.scp.cosmetics.element.preview;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.ParticleProperties;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.player.PlayerModel;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.EntityUtil;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.texture.TextureData;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.CircleParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParticleCosmeticsPreviewElement extends CosmeticsPreviewElement<ParticleProperties> {

    long nextSpawn;
    ParticleData particleData;

    public ParticleCosmeticsPreviewElement() {
        val playerEntity = EntityUtil.createFakePlayer();
        val playerModel = new PlayerModel()
                .setScaleModel(166)
                .setEntityPlayer(playerEntity)
                .setOriginAndAlign(Relative.BOTTOM)
                .setRenderLayer(Long.MAX_VALUE);

        val particleSystem = new ParticleSystem();
        particleSystem.registerEvent(PostRenderEvent.class, event -> {
            if (particleData == null) return;

            val current = System.currentTimeMillis();
            if (current < nextSpawn) return;
            nextSpawn = current + 1_000;
            particleSystem.spawnParticles(particleData, new CircleParticleZone(10), new V3(), 5);
        });

        setPos(new V3(0, -56));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(playerModel, particleSystem);
    }

    private static ParticleData getParticleData(ParticleProperties properties) {
        val particles = properties.getParticles().stream()
                .map(ParticleTextures::getByName)
                .toArray(TextureData[]::new);
        val textures = particles.length == 0 ? new TextureData[]{ParticleTextures.GLITTER_4} : particles;
        return ParticleData.builder()
                .size(new StableDoubleValue(30))
                .sizeCurve(
                        Curve.builder()
                                .addPoint(0, 0.3)
                                .addPoint(0.2, 1)
                                .addPoint(1, 0)
                                .build()
                )
                .rotationZ(new StableDoubleValue(180))
                .velocity(new RandomDoubleValue(-3, 3))
                .lifeTicks(new RandomIntValue(35, 50))
                .textureStorage(new RandomTexture(textures))
                .build();
    }

    @Override
    protected void setItem(CosmeticsItem item, ParticleProperties properties) {
        particleData = getParticleData(properties);
    }

}
