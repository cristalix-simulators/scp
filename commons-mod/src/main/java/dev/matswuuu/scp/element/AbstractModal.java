package dev.matswuuu.scp.element;

import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.math.Relative;

public class AbstractModal extends GuiModal {

    protected VerticalLayout root;
    protected Header header;

    public AbstractModal() {
        this.root = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER);
        addChild(root);
    }

    protected void setHeader(String title) {
        root.removeChild(header);
        this.header = new Header(title, this);

        header.setSizeX(root.getSizeX() - root.getInset().getX() * 2);
        root.addChild(0, header);
    }

}
