package dev.matswuuu.scp.lobby.target.listener;

import dev.matswuuu.scp.lobby.target.TargetEntityService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.entity.EntityDeathEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityDeathEventTargetEventListener
        implements BukkitEventListener<EntityDeathEvent> {

    TargetEntityService targetEntityService;

    @Override
    public void onEvent(EntityDeathEvent event) {
        var entity = event.getEntity();
        if (!targetEntityService.isTrackingEntity(entity)) return;

        event.setCancelled(true);
        event.setDroppedExp(0);
        event.getDrops().clear();
        event.setShouldPlayDeathSound(false);

        var attribute = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        event.setReviveHealth(attribute.getBaseValue());
    }

}
