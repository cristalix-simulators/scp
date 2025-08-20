package dev.matswuuu.scp.cosmetics.element.preview;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.SoundProperties;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.Slider;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.SliderUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class SoundCosmeticsPreviewElement extends CosmeticsPreviewElement<SoundProperties> {

    ResourceLocation sound;

    public SoundCosmeticsPreviewElement() {
        val text = new Text();
        val volumeSlider = new Slider(1, false)
                .setSize(new V3(320, 26));
        volumeSlider.registerEvent(SliderUpdateEvent.class, event -> {
            val value = (int) (event.getProgress() * 100);
            text.setValue(I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_SOUND_VOLUME, value));
        });

        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(text, volumeSlider);

        val button = new Button(SCPi18n.SCP_LOBBY_COSMETICS_SOUND_PLAY)
                .setPlaySound(false);
        button.registerEvent(ButtonLeftActionEvent.class, event ->
                SoundPlayer.play(sound, (float) volumeSlider.getValue())
        );

        volumeSlider.setStep(1);

        setSpacing(14);
        setOriginAndAlign(Relative.CENTER);
        addChild(layout, button);
    }

    @Override
    protected void setItem(CosmeticsItem item, SoundProperties properties) {
        sound = ResourceLocation.of(properties.getSoundLocation());
    }

}
