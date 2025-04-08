package dev.matswuuu.scp.lobby.plugin.item.data.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.Value;
import org.bukkit.Particle;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@Value
public class ThrownGrenade {

    long thrownTime = System.currentTimeMillis();
    UUID thrower;
    Item entity;
    ItemStack itemStack;

    public double getRadius() {
        return NBTUtils.getDouble(itemStack, ItemNBT.GRENADE_RADIUS);
    }

    public Particle getExplosionParticle() {
        return Particle.valueOf(NBTUtils.getString(itemStack, ItemNBT.GRENADE_EXPLOSION_PARTICLE));
    }

    public int getParticleCount() {
        return NBTUtils.getInt(itemStack, ItemNBT.GRENADE_PARTICLE_COUNT);
    }

    public long getExplosionTime() {
        return NBTUtils.getLong(itemStack, ItemNBT.GRENADE_EXPLOSION_TIME);
    }

    public double getSpeed() {
        return NBTUtils.getDouble(itemStack, ItemNBT.GRENADE_SPEED_MULTIPLIER);
    }

    public boolean canExplode() {
        return System.currentTimeMillis() > thrownTime + getExplosionTime();
    }

}
