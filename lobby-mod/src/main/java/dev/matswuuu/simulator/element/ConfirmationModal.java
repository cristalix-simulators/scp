package dev.matswuuu.simulator.element;

import dev.xdark.clientapi.ClientApi;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.TextUtil;

import java.util.List;

public class ConfirmationModal extends GuiModal {

    private final Text textElement;
    private final AbstractButton<?> confirmButton;
    private final AbstractButton<?> cancelButton;
    private final AbstractElement<?> rootElement;

    private Runnable onAccept;

    public ConfirmationModal(AbstractGuiScreen screen) {
        this.textElement = new Text()
                .setAutoSkip(300)
                .setSize(new V3(350, 94))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP);
        this.confirmButton = initConfirmButton();
        this.cancelButton = initCancelButton();

        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(confirmButton, cancelButton);

        this.rootElement = new VerticalLayout()
                .setSpacing(28)
                .setInset(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(textElement, buttonLayout);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (modal, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress))
        );
        setCloseAnimation(0.26, (modal, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress))
        );
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize<?> ?
                ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    private AbstractButton<?> initConfirmButton() {
        Button confirmButton = new Button("Да", ButtonColor.GREEN)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            confirmButton.setActiveInstant(false);
            cancelButton.setActiveInstant(false);

            Animation.stop(this, "open_close");
            close();

            if (onAccept != null) {
                onAccept.run();
            }
        });

        return confirmButton;
    }

    private AbstractButton<?> initCancelButton() {
        Button cancelButton = new Button("Нет", ButtonColor.RED)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());
        return cancelButton;
    }

    public void open(String text, Runnable onAccept) {
        confirmButton.setActiveInstant(true);
        cancelButton.setActiveInstant(true);

        ClientApi clientApi = Enginex.getClientApi();
        List<String> formatted = clientApi.fontRenderer().listFormattedStringToWidth(
                TextUtil.getLocalizedText(text), 300);
        textElement.setValue(formatted);

        V3 buttonSize = new V3(textElement.getSize().getX() / 2, 38);
        confirmButton.setSize(buttonSize);
        cancelButton.setSize(buttonSize);

        this.onAccept = onAccept;
        super.open();
    }
}

