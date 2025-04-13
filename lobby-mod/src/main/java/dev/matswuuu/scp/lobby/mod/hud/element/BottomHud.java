package dev.matswuuu.scp.lobby.mod.hud.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BottomHud extends VerticalLayout {

    VerticalLayout usingItemLayout;

    public BottomHud() {
        usingItemLayout = new VerticalLayout()
                .setSpacing(8);

        val healthBar = new ProgressBar(0, 0, Palette.RED)
                .setCarveSize(2)
                .setSize(new V3(364, 24));
        val staminaBar = new ProgressBar(0, 0, Palette.YELLOW)
                .setCarveSize(2)
                .setSize(new V3(364, 8));

        setSpacing(4);
        setPos(new V3(0, -48));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(usingItemLayout, healthBar, staminaBar);

        registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val health = player.getHealth();
            val maxHealth = player.getMaxHealth();
            val healthProgress = health / maxHealth;

            healthBar.setProgress(healthProgress)
                    .setText(String.format("\uE19A %s/%s", (int) health, (int) maxHealth));

            val staminaProgress = player.getCustomNbt().getInteger("stamina") / 100;
            staminaBar.setProgress(staminaProgress);


            val removed = usingItemLayout.getChilds().stream()
                    .filter(e -> e != null && ((UsingItemElement) e).getProgressBar().getProgress() == 0)
                    .collect(Collectors.toSet());
            usingItemLayout.removeChild(removed);
        });
    }

}
