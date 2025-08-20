package dev.matswuuu.scp.cosmetics.element.modal;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.payload.BuyCosmeticsPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConfirmationModal extends GuiModal {

    Text text;

    @NonFinal
    String itemName;

    public ConfirmationModal(GuiScreenResize<?> screen) {
        text = new Text()
                .setAutoSkip(300)
                .setSize(new V3(350, 94))
                .setOriginAndAlign(Relative.TOP);

        val donateButton = getBuyButton(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_BUY_DONATE, "donate");
        donateButton.setButtonColor(ButtonColor.BLUE);
        val coinsButton = getBuyButton(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_BUY_COINS, "coins");
        coinsButton.setButtonColor(ButtonColor.GREEN);

        val size = Math.max(donateButton.getSize().getX(), coinsButton.getSize().getX());
        donateButton.setSizeX(size);
        coinsButton.setSizeX(size);

        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(donateButton, coinsButton);

        val cancelButton = new MaterialButton(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_CANCEL)
                .setButtonColor(ButtonColor.RED)
                .setSizeX(buttonLayout.getSize().getX())
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        val rootElement = new VerticalLayout()
                .setSpacing(14)
                .setInset(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, buttonLayout, cancelButton);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (1 - 0.5 * progress)));
    }

    private AbstractButton<?> getBuyButton(String text, String currency) {
        val button = new MaterialButton(text)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        button.registerEvent(ButtonActionEvent.class, event -> {
            val payload = new BuyCosmeticsPayload(itemName, currency);
            MessageService.get().sendJson(SCPChannel.COSMETICS_BUY, payload);
            close();
        });
        return button;
    }

    public void open(String itemName) {
        this.itemName = itemName;

        val localizedName = String.format(I18nPattern.COSMETICS_ITEM_NAME, itemName);
        text.setValue(I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_TEXT, localizedName));

        open();
    }

}