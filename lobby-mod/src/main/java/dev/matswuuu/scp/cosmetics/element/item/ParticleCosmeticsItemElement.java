package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.scp.cosmetics.configuration.ParticleProperties;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.V3;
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

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParticleCosmeticsItemElement extends CosmeticsItemElement<ParticleProperties> {

    long nextSpawn;

    public ParticleCosmeticsItemElement(Map<String, Currency> currencyMap,
                                        CosmeticsItem item,
                                        CosmeticsProperties properties) {
        super(currencyMap, item, properties);
    }

    @Override
    protected AbstractElement<?> getDisplay(ParticleProperties properties) {
        val particles = properties.getParticles().stream()
                .map(ParticleTextures::getByName)
                .toArray(TextureData[]::new);
        val textures = particles.length == 0 ? new TextureData[]{ParticleTextures.GLITTER_4} : particles;
        val particleData = ParticleData.builder()
                .size(new StableDoubleValue(30))
                .sizeCurve(
                        Curve.builder()
                                .addPoint(0, 0.3)
                                .addPoint(0.2, 1)
                                .addPoint(1, 0)
                                .build()
                )
                .rotationZ(new StableDoubleValue(180))
                .velocity(new RandomDoubleValue(-2, 2))
                .lifeTicks(new RandomIntValue(30, 45))
                .textureStorage(new RandomTexture(textures))
                .build();
        val particleSystem = new ParticleSystem()
                .setPos(new V3(0, 84));
        particleSystem.registerEvent(PostRenderEvent.class, event -> {
            val current = System.currentTimeMillis();
            if (current < nextSpawn) return;
            nextSpawn = current + 1_000;
            particleSystem.spawnParticles(particleData, new CircleParticleZone(3), new V3(), 5);
        });

        return particleSystem;
    }

}
