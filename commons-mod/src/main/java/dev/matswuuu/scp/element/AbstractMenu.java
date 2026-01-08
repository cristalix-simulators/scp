package dev.matswuuu.scp.element;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import lombok.Getter;

public abstract class AbstractMenu extends GuiScreenResize<VerticalLayout> {

    protected Header header;

    public AbstractMenu() {
        super(new VerticalLayout());

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62);
    }

    protected void setHeader(String title) {
        removeChild(header);
        this.header = new Header(title, this);

        VerticalLayout root = getRootElement();
        header.setSizeX(root.getSizeX() - root.getInset().getX() * 2);
        root.addChild(0, header);
    }

}
