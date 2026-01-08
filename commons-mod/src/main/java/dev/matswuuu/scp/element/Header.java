package dev.matswuuu.scp.element;

import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.math.Relative;
import lombok.Getter;

@Getter
public class Header extends Container {

    private final Text titleText;
    private final CloseText closeText;

    public Header(String title, AbstractGuiScreen screen) {
        this.titleText = new Text(title);
        this.closeText = new CloseText(screen);
        closeText.setOriginAndAlign(Relative.TOP_RIGHT);

        setSizeY(16);
        addChild(titleText, closeText);
    }

    public Header(String title, GuiModal modal) {
        this.titleText = new Text(title);
        this.closeText = new CloseText(modal);
        closeText.setOriginAndAlign(Relative.TOP_RIGHT);

        setSizeY(16);
        addChild(titleText, closeText);
    }

}
