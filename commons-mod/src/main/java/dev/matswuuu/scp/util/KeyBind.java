package dev.matswuuu.scp.util;

import dev.matswuuu.scp.SCPMod;
import dev.xdark.clientapi.event.input.KeyBindingPress;
import dev.xdark.clientapi.settings.KeyBinding;
import dev.xdark.clientapi.settings.SettingsManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import lombok.Getter;

import java.util.function.Function;

public class KeyBind {

    private static final int COOLDOWN = 200;
    public static final String CATEGORY = SCPMod.BIND_CATEGORY;

    @Getter
    private final KeyBinding keyBinding;
    private final Runnable onPress;
    private long lastPress;

    private KeyBind(KeyBinding keyBinding, Runnable onPress) {
        this.keyBinding = keyBinding;
        this.onPress = onPress;
    }

    public static KeyBind of(String description,
                             int defaultKey,
                             Runnable onPress) {
        KeyBinding keyBinding = KeyBinding.Builder.builder()
                .description(description)
                .category(CATEGORY)
                .keyCode(defaultKey)
                .build();
        SettingsManager settingsManager = Enginex.getClientApi().settingsManager();
        boolean registered = settingsManager.getBindingByName(description) != null;
        if (!registered) {
            settingsManager.registerBinding(keyBinding);
        }

        KeyBind keyBind = new KeyBind(keyBinding, onPress);
        Enginex.registerEvent(KeyBindingPress.class, event -> {
            if (description.equals(event.getName())) {
                keyBind.press();
            }
        });

        return keyBind;
    }

    public static String getDisplayString(KeyBinding keyBinding) {
        return Enginex.getClientApi().settingsManager().getKeyDisplayString(keyBinding.getKeyCode());
    }

    public static Text bindText(KeyBind keyBind) {
        Text bindText = new Text();
        bindText.registerEvent(PreTickEvent.class, event ->
                bindText.setValue(getDisplayString(keyBind.getKeyBinding()))
        );
        return bindText;
    }

    public static void updateText(KeyBind keyBind,
                                  Text textElement,
                                  Function<String, String> text) {
        textElement.registerEvent(PreTickEvent.class, event -> {
            String displayString = getDisplayString(keyBind.getKeyBinding());
            textElement.setValue(text.apply(displayString));
        });
    }

    public void press() {
        long current = System.currentTimeMillis();
        if (lastPress + COOLDOWN > current) return;
        lastPress = current;
        onPress.run();
    }

}
