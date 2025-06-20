package dev.matswuuu.scp.item.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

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
            val currentPos = EntityUtil.getEntityV3(entity);
            val start = bullet.getStartPos();
            val maxDistance = bullet.getMaxDistance();
            val block = world.getBlockState(currentPos.getX(), currentPos.getY(), currentPos.getZ()).getBlock();
            val id = block.getId();

            if ((BlockUtil.isSolid(block) || id > 3_000) && !Constant.BULLET_IGNORE.contains(id)) {
                iterator.remove();
                world.removeEntity(entity);
                continue;
            }

            if (start.squaredDistance(currentPos) > maxDistance) {
                iterator.remove();
                world.removeEntity(entity);
                continue;
            }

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

    private void shoot(EntityPlayer shooter, ItemStack gun) {
        val nbt = gun.getTagCompound();
        val maxDistance = Math.pow(nbt.getDouble(ItemNBT.MAX_DISTANCE), 2);

        val start = new V3(shooter.getX(), shooter.getY() + 1.25, shooter.getZ());

        val vec3d = shooter.getLookVec();
        val direction = new MutableV3(vec3d.getX(), vec3d.getY(), vec3d.getZ()).multiply(7);

        val world = Enginex.getWorld();
        val entity = Enginex.getClientApi().entityProvider().newEntity(EntityProvider.SNOWBALL, world);
        entity.teleport(start.getX(), start.getY(), start.getZ());
        entity.setMotion(direction.getX(), direction.getY(), direction.getZ());
        entity.setNoGravity(true);
        world.spawnEntity(entity);

        val bullet = new ShotBullet(shooter.getUniqueID(), entity, maxDistance, start);
        shotBullets.add(bullet);
    }

    private void shoot(int entityId, ItemStack gun) {
        val self = Enginex.getPlayer();
        val entity = entityId == self.getEntityId() ?
                self : Enginex.getWorld().getEntity(entityId);
        if (entity != null) shoot((EntityPlayer) entity, gun);
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> tick());
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.GUN_SHOOT,
                data -> {
                    val entityId = data.readInt();
                    val gun = data.readItem();
                    shoot(entityId, gun);
                }
        );
    }

}
