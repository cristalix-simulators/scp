package dev.matswuuu.scp.hud.element;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.xdark.clientapi.world.GameMode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatsContainer extends VerticalLayout {

    VerticalLayout usingItemLayout;
    ProgressBar healthBar;
    ProgressBar staminaBar;

    @NonFinal
    boolean active;

    public StatsContainer() {
        usingItemLayout = new VerticalLayout()
                .setSpacing(8);

        healthBar = new ProgressBar(0, 0, Palette.RED)
                .setCarveSize(2)
                .setSize(new V3(364, 24))
                .setTooltip(SCPi18n.SCP_GAME_HUD_HEALTH, true);
        staminaBar = new ProgressBar(0, 0, Palette.YELLOW)
                .setCarveSize(2)
                .setSize(new V3(364, 8))
                .setTooltip(SCPi18n.SCP_GAME_HUD_STAMINA, true);

        setSpacing(4);
        setPos(new V3(0, -48));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(usingItemLayout, healthBar, staminaBar);
        setEnabled(false);

        registerEvent(PreTickEvent.class, event -> {
            if (!active) return;

            val player = Enginex.getPlayer();
            setEnabled(!player.isSpectator());

            updateHealth();
            updateStamina();

            val removed = usingItemLayout.getChildren().stream()
                    .filter(e -> e != null && ((UsingItemElement) e).getProgressBar().getProgress() == 0)
                    .collect(Collectors.toSet());
            usingItemLayout.removeChild(removed);
        });
    }

    private void updateHealth() {
        val player = Enginex.getPlayer();
        val health = player.getHealth();
        val maxHealth = player.getMaxHealth();
        val healthProgress = health / maxHealth;
        healthBar.setProgress(healthProgress)
                .setText(String.format("\uE19A %s/%s", (int) health, (int) maxHealth));
    }

    private void updateStamina() {
        val player = Enginex.getPlayer();
        val nbt = player.getCustomNbt();

        val unlimitedStamina = nbt.getBoolean(SCPNBT.UNLIMITED_STAMINA);
        staminaBar.setEnabled(!unlimitedStamina);
        if (unlimitedStamina) return;

        val staminaProgress = nbt.hasKey(SCPNBT.STAMINA)
                ? nbt.getInteger(SCPNBT.STAMINA) / 500D
                : 1D;
        if (staminaProgress == 0) {
            player.setSprinting(false);
        }

        staminaBar.setProgress(staminaProgress);
    }

    public StatsContainer setActive(boolean active) {
        this.active = active;
        return this;
    }

}
