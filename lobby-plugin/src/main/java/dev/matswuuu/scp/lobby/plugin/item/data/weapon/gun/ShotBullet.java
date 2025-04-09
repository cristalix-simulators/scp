package dev.matswuuu.scp.lobby.plugin.item.data.weapon.gun;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShotBullet {

    long shotTime = System.currentTimeMillis();
    UUID shooter;
    ItemStack gun;
    Vector direction;
    double stepSize;

    @Setter
    @NonFinal
    Location location;

    public ShotBullet(UUID shooter, ItemStack gun,
                      Vector direction, Location location) {
        this.shooter = shooter;
        this.gun = gun;
        this.direction = direction;
        this.stepSize = direction.length() / 10D;
        this.location = location;
    }

}
