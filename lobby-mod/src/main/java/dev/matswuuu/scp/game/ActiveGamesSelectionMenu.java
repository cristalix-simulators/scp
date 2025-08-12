package dev.matswuuu.scp.game;

import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.awt.*;
import java.util.Collections;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActiveGamesSelectionMenu extends GuiScreenResize<CarvedRectangle> {

    V3 size = new V3(558 / 2D, 234 / 2D);

    public ActiveGamesSelectionMenu() {
        super(new CarvedRectangle());

        val gamesScroll = new VerticalScrollView<>(GridLayout.class);
        val layout = gamesScroll.getLayout()
                .setColumns(3)
                .setRows(4)
                .setSpacing(14);
        gamesScroll.getHandle()
                .setColor(Palette.GREY_62);
        gamesScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val columns = layout.getColumns();
        val rows = layout.getRows();

        gamesScroll.setSize(size.multiply(new V3(columns, rows)).add(new V3((columns - 1) * 14, (rows - 1) * 14)))
                .setPos(new V3(14, 14));

        for (int i = 0; i < 50; i++) {
            gamesScroll.addChild(getGame());
        }

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setSize(gamesScroll.getSize().add(new V3(28 + 14, 28)))
                .setColor(Palette.GREY_DARK_62)
                .addChild(gamesScroll);
    }

    private CarvedRectangle getGame() {
        return new CarvedRectangle()
                .setSize(size)
                .setColor(Palette.GRAY_DARK_62);
    }

}
