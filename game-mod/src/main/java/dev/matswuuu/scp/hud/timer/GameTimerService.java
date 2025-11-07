package dev.matswuuu.scp.hud.timer;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.hud.HudService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.framework.qual.Covariant;
import org.lwjgl.input.Keyboard;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class GameTimerService implements Manager {

    final HudService hudService;

    ProgressBar playerProgressBar;
    ProgressBar timerProgressBar;

    @Override
    public void initialize() {
        playerProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(364, 12))
                .setPos(new V3(0, -48))
                .setOriginAndAlign(Relative.BOTTOM);
        playerProgressBar.getTextElement()
                .setShadow(true)
                .setPos(new V3(0, -8))
                .setOrigin(Relative.BOTTOM)
                .setAlign(Relative.TOP);

        timerProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(364, 32))
                .setPos(new V3(0, 16))
                .setOriginAndAlign(Relative.TOP);
        timerProgressBar.getTextElement()
                .setShadow(true);
        timerProgressBar.registerEvent(PreRenderEvent.class, event -> {
            if (!timerProgressBar.isEnabled()) return;

            val settings = Enginex.getGameSettings();
            val tabOpened = Keyboard.isKeyDown(settings.getPlayerListShortcutKey());
            val socialsOpened = settings.isSocialsMenuOpened();
            if (!socialsOpened) {
                timerProgressBar.setAlpha(settings.isDebugInfoHidden() && !tabOpened ? 1 : 0);
            }
        });
        timerProgressBar.registerEvent(ProgressBarTimerTickEvent.class, event -> {
            val elapsedSeconds = event.getSeconds();
            val minutes = elapsedSeconds / 60;
            val seconds = elapsedSeconds % 60;
            val timeLeft = String.format("%02d:%02d", minutes, seconds);
            timerProgressBar.setText(I18n.of(SCPi18n.SCP_GAME_TIMER_START_IN, timeLeft));
            setTimerState(elapsedSeconds > 0);
        });

        Overlay.add(playerProgressBar, timerProgressBar);

        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
        val spectate = playerInfo.getGameProfile().getProperties().containsKey("spectate");
        setTimerState(!spectate);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.TIMER_UPDATE,
                data -> {
                    val waiting = data.readInt();
                    val required = data.readInt();
                    val start = data.readLong();
                    val end = data.readLong();
                    updateTimer(waiting, required, start, end);
                }
        );
    }

    public void setTimerState(boolean enabled) {
        hudService.getHud().setEnabled(!enabled);
        playerProgressBar.setEnabled(enabled);
        timerProgressBar.setEnabled(enabled);
    }

    private void updateTimer(int waiting, int required,
                             long start, long end) {
        setTimerState(System.currentTimeMillis() < end);

        val count = I18n.of(SCPi18n.SCP_GAME_TIMER_PLAYERS_COUNT, waiting, required);
        playerProgressBar.setProgress((double) waiting / required)
                .setText(I18n.of(SCPi18n.SCP_GAME_TIMER_WAITING_PLAYERS, count));
        timerProgressBar.setTimer(start, end);
    }

}
