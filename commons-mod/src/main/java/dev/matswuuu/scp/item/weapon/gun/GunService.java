package dev.matswuuu.scp.item.weapon.gun;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.bind.BindInitializer;
import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.CooldownUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.input.KeyBindingChangeState;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import org.lwjgl.input.Keyboard;

import java.util.Collection;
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

    private void shoot(EntityPlayer shooter, double maxDistance) {
        val start = new V3(shooter.getX(), shooter.getY() + 1.25, shooter.getZ());

        val vec3d = shooter.getLookVec();
        val direction = new MutableV3(vec3d.getX(), vec3d.getY(), vec3d.getZ()).multiply(7);

        val world = Enginex.getWorld();
        val entity = Enginex.getClientApi().entityProvider().newEntity(EntityProvider.EGG, world);
        entity.teleport(start.getX(), start.getY(), start.getZ());
        entity.setMotion(direction.getX(), direction.getY(), direction.getZ());
        entity.setNoGravity(true);
        world.spawnEntity(entity);

        val bullet = new ShotBullet(shooter.getUniqueID(), entity, maxDistance, start);
        shotBullets.add(bullet);
    }

    private void shoot(int entityId, double maxDistance) {
        val self = Enginex.getPlayer();
        val entity = entityId == self.getEntityId() ?
                self : Enginex.getWorld().getEntity(entityId);
        if (entity != null) shoot((EntityPlayer) entity, maxDistance);
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> tick());
        Enginex.registerEvent(KeyBindingChangeState.class, event -> {
            if (!event.getName().equals(BindInitializer.RELOAD_GUN_BINDING.getDescription())) return;
            if (!event.isPressed()) return;

            val currentItem = Enginex.getPlayer().getHeldItemMainhand();
            val nbt = currentItem.getTagCompound();
            if (nbt == null) return;
            if (!nbt.getString(ItemNBT.TYPE).equals(ItemNBT.GUN_TYPE)) return;

            CooldownUtil.execute("reload-gun", () ->
                    ModTransferManager.get().send(SCPChannel.GUN_RELOAD), 1, TimeUnit.SECONDS);
        });
        Enginex.registerEvent(KeyBindingChangeState.class, event -> {
            if (!event.getName().equals(BindInitializer.MICRO_HID_STOP_BINDING.getDescription())) return;
            if (!event.isPressed()) return;

            val currentItem = Enginex.getPlayer().getHeldItemMainhand();
            val nbt = currentItem.getTagCompound();
            if (nbt == null) return;
            if (!nbt.getString(ItemNBT.TYPE).equals(ItemNBT.MICRO_HID_TYPE)) return;

            CooldownUtil.execute("micro-hid-stop", () ->
                    ModTransferManager.get().send(SCPChannel.MICRO_HID_STOP), 1, TimeUnit.SECONDS);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.GUN_SHOOT,
                data -> {
                    val entityId = data.readInt();
                    val maxDistance = Math.pow(data.readDouble(), 2);
                    shoot(entityId, maxDistance);
                }
        );
    }

}
