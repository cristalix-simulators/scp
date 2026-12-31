package dev.matswuuu.scp.element;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public class ErrorModal extends AbstractModal {

    private final Text textElement;
    private String reason;

    public ErrorModal() {
        this.textElement = new Text()
                .setAutoSkip(300);

        VerticalLayout textLayout = new VerticalLayout()
                .setInset(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(textElement);
        root.addChild(textLayout);

        setCloseOnEsc(true);
    }

    public ErrorModal setErrorText(String reason, String text) {
        this.reason = reason;
        textElement.setValue(text);
        setHeader("Ошибка");
        return this;
    }

}
