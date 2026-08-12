package dev.matswuuu.scp.cosmetics.element.modal;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.payload.BuyCosmeticsPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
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

    Button confirmButton;
    Button cancelButton;
    Text text;

    @NonFinal
    String itemName;

    public ConfirmationModal(GuiScreenResize<?> screen) {
        text = new Text()
                .setAutoSkip(300)
                .setSize(new V3(350, 94))
                .setOriginAndAlign(Relative.TOP);

        this.confirmButton = new Button("Да")
                .setButtonColorInstant(ButtonColor.GREEN)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        this.cancelButton = new Button(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_CANCEL)
                .setButtonColor(ButtonColor.RED)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            val payload = new BuyCosmeticsPayload(itemName, "coins");
            MessageService.get().sendJson(SCPChannel.COSMETICS_BUY, payload);
            close();
        });
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(confirmButton, cancelButton);

        val rootElement = new VerticalLayout()
                .setInset(10)
                .setSpacing(10)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, buttonLayout);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (1 - 0.5 * progress)));
    }

    public void open(String itemName) {
        this.itemName = itemName;

        val localizedName = String.format(I18nPattern.COSMETICS_ITEM_NAME, itemName);
        text.setValue(I18n.of(SCPi18n.SCP_LOBBY_COSMETICS_CONFIRMATION_TEXT, localizedName));

        V3 textSize = text.getSize();
        double buttonX = (textSize.getX() - 10) / 2;
        confirmButton.setSizeX(buttonX);
        cancelButton.setSizeX(buttonX);

        open();
    }

}