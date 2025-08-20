package dev.matswuuu.scp.cosmetics.element;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ControlLayout extends HorizontalLayout {

    Text ownedText;
    @Getter
    Checkbox ownedCheckbox;
    Text purchasableText;
    @Getter
    Checkbox purchasableCheckbox;

    public ControlLayout(CosmeticsMenu cosmeticsMenu) {
        ownedText = new Text();
        ownedCheckbox = new Checkbox();
        ownedCheckbox.registerEvent(MouseLeftClickEvent.class, event -> cosmeticsMenu.updateItems());
        purchasableText = new Text();
        purchasableCheckbox = new Checkbox();
        purchasableCheckbox.registerEvent(MouseLeftClickEvent.class, event -> cosmeticsMenu.updateItems());

        setSpacing(8);
        setOriginAndAlign(Relative.CENTER);
        addChild(group(ownedCheckbox, ownedText), group(purchasableCheckbox, purchasableText));
    }

    private static HorizontalLayout group(AbstractElement<?>... elements) {
        return new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(elements);
    }

    public void setOwned(int owned) {
        ownedText.setValue(I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_OWNED, owned));
    }

    public void setPurchasable(int purchasable) {
        purchasableText.setValue(I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_PURCHASABLE, purchasable));
    }

}
