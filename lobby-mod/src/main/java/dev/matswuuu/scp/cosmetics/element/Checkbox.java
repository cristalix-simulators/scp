package dev.matswuuu.scp.cosmetics.element;

import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Checkbox extends Text {

    ResourceLocation clickSound = Sound.RANDOM_CLICK;
    boolean checked;

    public Checkbox() {
        registerEvent(MouseLeftClickEvent.class, event -> setChecked(!checked));
        setChecked(false);
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
        setValue(checked ? "\uE3F2" : "\uE3FB");
        SoundPlayer.play(clickSound, 0.6F);
    }

}