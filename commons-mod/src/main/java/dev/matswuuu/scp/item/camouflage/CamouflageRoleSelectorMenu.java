package dev.matswuuu.scp.item.camouflage;

import dev.matswuuu.scp.role.RoleData;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.List;

public class CamouflageRoleSelectorMenu extends GuiScreenResize<CarvedRectangle> {

    public CamouflageRoleSelectorMenu(List<RoleData> roles) {
        super(new CarvedRectangle());

        val roleScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(64 * 4 + 14 * 3, 64 * 4 + 14 * 3))
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        roleScroll.getLayout()
                .setColumns(4)
                .setSpacing(14);
        roleScroll.getHandle()
                .setColor(Palette.GREY_62);
        roleScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        for (val role : roles) {
            val roleHead = new PlayerHead(role.getSkinURL())
                    .setSize(new V3(48, 48))
                    .setOriginAndAlign(Relative.CENTER);
            val roleElement = new Button(ButtonColor.GRAY_62)
                    .setSize(new V3(64, 64))
                    .addChild(roleHead)
                    .setTooltip(String.format(I18nPattern.ROLE_NAME, role.getName()));
            roleScroll.addChild(roleElement);
        }

        getRootElement()
                .setSize(roleScroll.getSize().add(new V3(28 + 14, 28)))
                .setColor(Palette.GREY_DARK_62)
                .addChild(roleScroll);
    }

}
