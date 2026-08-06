package dev.matswuuu.scp.item.weapon.gun;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.SCPMod;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.CooldownUtil;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.MessageService;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.input.KeyBindingChangeState;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService implements Bean {

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();

    private void tick() {
        val iterator = shotBullets.iterator();
        val world = Enginex.getWorld();

        while (iterator.hasNext()) {
            val bullet = iterator.next();
            val entity = bullet.getEntity();
            val currentPos = new V3(entity.getX(), entity.getY(), entity.getZ());
            val start = bullet.getStartPos();
            val maxDistance = bullet.getMaxDistance();
            val block = world.getBlockState(currentPos.getX(), currentPos.getY(), currentPos.getZ()).getBlock();
            val id = block.getId();

            if ((BlockUtil.isSolid(block) || id > 3_000) && !Constant.BULLET_IGNORE.contains(id)) {
                iterator.remove();
                world.removeEntity(entity);
//                entity.remove();
                continue;
            }

            if (start.squaredDistance(currentPos) > maxDistance) {
                iterator.remove();
                world.removeEntity(entity);
//                entity.remove();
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
//                entity.remove();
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
        Enginex.sendChatMessage(entity);
//        entity.spawn();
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
    public void init() {
        Enginex.registerEvent(GameLoop.class, event -> tick());
        Enginex.registerEvent(KeyBindingChangeState.class, event -> {
            if (!event.getName().equals(SCPMod.RELOAD_GUN_BINDING.getKeyBinding().getDescription())) return;
            if (!event.isPressed()) return;

            val currentItem = Enginex.getPlayer().getHeldItemMainhand();
            val nbt = currentItem.getTagCompound();
            if (nbt == null) return;
            if (!nbt.getString(SCPNBT.TYPE).equals(SCPNBT.GUN_TYPE)) return;

            CooldownUtil.execute("reload-gun", () ->
                    MessageService.get().sendJson(SCPChannel.GUN_RELOAD, null), 1, TimeUnit.SECONDS);
        });
        Enginex.registerEvent(KeyBindingChangeState.class, event -> {
            if (!event.getName().equals(SCPMod.MICRO_HID_STOP_BINDING.getKeyBinding().getDescription())) return;
            if (!event.isPressed()) return;

            val currentItem = Enginex.getPlayer().getHeldItemMainhand();
            val nbt = currentItem.getTagCompound();
            if (nbt == null) return;
            if (!nbt.getString(SCPNBT.TYPE).equals(SCPNBT.MICRO_HID_TYPE)) return;

            CooldownUtil.execute("micro-hid-stop", () ->
                    MessageService.get().sendJson(SCPChannel.MICRO_HID_STOP, null), 1, TimeUnit.SECONDS);
        });

        ModTransfer.registerChannel(SCPChannel.GUN_SHOOT, data -> {
            val entityId = data.readInt();
            val maxDistance = Math.pow(data.readDouble(), 2);
            shoot(entityId, maxDistance);
        });
    }

}