package dev.matswuuu.scp.lobby.mod.hud.element;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class PlayerStatContainer extends VerticalLayout {

    public PlayerStatContainer() {
        val healthBar = new ProgressBar(0, 0, Palette.RED)
                .setCarveSize(2)
                .setSize(new V3(364, 24));

        val staminaBar = new ProgressBar(0, 0, Palette.BLUE)
                .setCarveSize(2)
                .setSize(new V3(364, 8));

        setSpacing(4);
        setPos(new V3(0, -48));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(healthBar, staminaBar);

        registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val health = player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            staminaBar.setProgress(progress);
            healthBar.setProgress(progress)
                    .setText(String.format("\uE19A %s/%s", (int) health, (int) maxHealth));
        });
    }

}
