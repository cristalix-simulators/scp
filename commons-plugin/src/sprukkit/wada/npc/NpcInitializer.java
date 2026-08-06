package dev.matswuuu.sprukkit.wada.npc;

import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.wada.npc.configuration.FlexibleNpcConfiguration;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NpcInitializer {

    GameWorldService gameWorldService;
    FlexibleNpcConfiguration npcConfiguration;
    Wada wada;

    @PostConstruct
    public void init() {
        for (var npcProperties : npcConfiguration.getProperties()) {
            var point = npcProperties.getPointLocation();
            var location = gameWorldService.getUniquePointLocation(point);
            if (location == null) {
                throw new IllegalArgumentException("Invalid point location: %s".formatted(point));
            }

            var builder = FlexibleNPC.builder()
                    .location(location)
                    .key(npcProperties.getKey())
                    .visibleWhenEmpty(npcProperties.isVisibleWhenEmpty())
                    .metadata(npcProperties.getMetadata())
                    .customName(npcProperties.getName())
                    .entityType(npcProperties.getEntityType())
                    .shouldLookAtPlayer(npcProperties.isLookAtPlayer())
                    .lookAtPlayerDistanceLimit(npcProperties.getLookAtPlayerDistance())
                    .personalization(npcProperties.getPersonalization())
                    .npcState(npcProperties.getState())
                    .visibilityDistance(npcProperties.getViewDistance())
                    .modelResourcePath(npcProperties.getModelResourcePath())
                    .currentModelAnimationId(npcProperties.getModelAnimationId())
                    .entityScaleData(npcProperties.getEntityScaleData())
                    .shouldHideInsteadOfRemove(npcProperties.isShouldHideInsteadOfRemove());
            if (npcProperties.getSkin() != null) {
                builder.skinFromUrl(npcProperties.getSkin());
            }
            if (npcProperties.getCape() != null) {
                builder.capeFromUrl(npcProperties.getCape());
            }

            for (var e : npcProperties.getEquipment().entrySet()) {
                builder.equipment(e.getKey(), e.getValue());
            }

            var npc = builder.build();
            wada.getFlexibleNPCManager().add(npc);
        }
    }

}
