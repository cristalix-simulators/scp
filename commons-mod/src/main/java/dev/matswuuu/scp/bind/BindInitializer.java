package dev.matswuuu.scp.bind;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.settings.KeyBinding;
import gg.cristalix.enginex.Enginex;
import lombok.val;
import lombok.var;
import org.lwjgl.input.Keyboard;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class BindInitializer implements Manager {

    private static final Set<KeyBinding> BINDINGS = new HashSet<>();
    public static final KeyBinding RELOAD_GUN_BINDING = registerKeyBinding(SCPi18n.SCP_BIND_RELOAD_GUN, Keyboard.KEY_R);
    public static final KeyBinding MICRO_HID_STOP_BINDING = registerKeyBinding(SCPi18n.SCP_BIND_MICRO_HID_STOP, Keyboard.KEY_G);

    private static KeyBinding registerKeyBinding(String description, int keyCode) {
        val settingsManager = Enginex.getClientApi().settingsManager();
        val existing = settingsManager.getBindingByName(description);
        if (existing != null) return existing;

        val keyBinding = KeyBinding.Builder.builder()
                .description(description)
                .category("SCP")
                .keyCode(keyCode)
                .build();
        BINDINGS.add(keyBinding);
        return keyBinding;
    }

    @Override
    public void syncInitialize() {
        val settingsManager = Enginex.getClientApi().settingsManager();
        for (val keyBinding : BINDINGS) {
            settingsManager.registerBinding(keyBinding);
        }
    }

}
