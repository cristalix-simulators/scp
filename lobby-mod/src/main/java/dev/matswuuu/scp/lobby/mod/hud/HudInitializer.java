package dev.matswuuu.scp.lobby.mod.hud;

import dev.matswuuu.scp.lobby.mod.hud.element.PlayerStatContainer;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import ru.cristalix.enginex.renderer.contexts.Overlay;

@Component
public class HudInitializer implements Manager {

    @Override
    public void initialize() {
        Overlay.add(new PlayerStatContainer());
    }

}
