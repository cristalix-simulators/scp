package dev.matswuuu.scp.lobby.mod.weapon;

import dev.matswuuu.scp.item.Gun;
import dev.matswuuu.scp.lobby.mod.scheduler.SchedulerService;
import dev.matswuuu.scp.lobby.mod.util.BlockUtil;
import dev.matswuuu.scp.lobby.mod.util.CooldownUtil;
import dev.matswuuu.scp.lobby.mod.weapon.data.ShotBullet;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.listener.mod.SprukkitModInitializedListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.block.handler.EntityCollisionHandler;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.entity.Travel;
import dev.xdark.clientapi.event.entity.Update;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.AbstractV3;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService implements Manager {

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();

    private void tick() {
        val iterator = shotBullets.iterator();
        val world = Enginex.getWorld();

        while (iterator.hasNext()) {
            val bullet = iterator.next();
            val entity = bullet.getEntity();

            val direction = bullet.getDirection();
            if (direction.getX() == 0 && direction.getY() == 0 && direction.getZ() == 0) {
                iterator.remove();
                world.removeEntity(entity);
                continue;
            }

            val v3 = EntityUtil.getEntityV3(entity);
            if (v3.squaredDistance(bullet.getStart()) > bullet.getDistance()) {
                iterator.remove();
                world.removeEntity(entity);
                continue;
            }

            val pos = v3.add(direction);
            entity.teleport(pos.getX(), pos.getY(), pos.getZ());
            direction.multiply(0.98);

            val shooter = bullet.getShooter();
            val bulletBB = entity.getEntityBoundingBox();

            for (val e : world.getLoadedEntityList()) {
                if (!(e instanceof EntityPlayer)) continue;
                if (e.getUniqueID().equals(shooter)) continue;
                if (!e.getEntityBoundingBox().intersects(bulletBB)) continue;

                iterator.remove();
                world.removeEntity(entity);
                break;
            }
        }
    }

    private double getBulletDistance(AbstractV3<?> start, AbstractV3<?> direction) {
        val world = Enginex.getWorld();

        AbstractV3<?> end = start;
        var i = 0D;
        while (end.squaredDistance(start) < 32 * 32) {
            end = start.clone().add(direction.clone().multiply(i += 0.5));
            val block = world.getBlockState(end.getX(), end.getY(), end.getZ()).getBlock();
            val id = block.getId();
            if ((BlockUtil.isSolid(block) || id > 3_000) && !Constant.BULLET_IGNORE.contains(id)) break;
        }

        return Math.floor(end.squaredDistance(start));
    }

    private void shoot(Entity shooter) {
        val start = new V3(shooter.getX(), shooter.getY() + 1.25, shooter.getZ());

        val vec3d = shooter.getLookVec();
        val direction = new MutableV3(vec3d.getX(), vec3d.getY(), vec3d.getZ()).multiply(1.5);
        val distance = getBulletDistance(start, direction);
        if (distance == 0) return;

        val world = Enginex.getWorld();
        val entity = Enginex.getClientApi().entityProvider().newEntity(EntityProvider.SNOWBALL, world);
        entity.teleport(start.getX(), start.getY(), start.getZ());
        entity.setNoGravity(true);
        world.spawnEntity(entity);

        val bullet = new ShotBullet(shooter.getUniqueID(), entity, start, distance, direction);
        shotBullets.add(bullet);
    }

    private void shoot(int entityId) {
        val self = Enginex.getPlayer();
        Entity entity = entityId == self.getEntityId() ?
                self : Enginex.getWorld().getEntity(entityId);
        if (entity != null) shoot(entity);
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> tick());
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.GUN_SHOOT,
                int.class, this::shoot
        );
    }

}
