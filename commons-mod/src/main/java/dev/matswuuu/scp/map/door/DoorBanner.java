package dev.matswuuu.scp.map.door;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.WorldObject;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.val;

public class DoorBanner extends CarvedRectangle implements WorldObject {

    public DoorBanner(int accessLevel) {
        val text = new Text()
                .setScale(0.24)
                .setOriginAndAlign(Relative.CENTER)
                .setPosZ(-0.02);

        if (accessLevel > 0) {
            text.setValue(I18n.of(SCPi18n.SCP_GAME_MAP_DOOR_ACCESS_BANNER,
                    I18n.of(SCPi18n.SCP_GAME_MAP_DOOR_CARD_ACCESS, accessLevel)));
        } else {
            text.setValue(I18n.of(SCPi18n.SCP_GAME_MAP_DOOR_ACCESS_BANNER, SCPi18n.SCP_GAME_MAP_DOOR_FREE_ACCESS));
        }

        val size = new V3(56, 16);
        setSize(size);
        setRenderSize(new V3(size.getX(), size.getY(), size.getX()));

        setCarveSize(2);
        setColor(Palette.WORLD_GRAY);
        setOrigin(new V3(0.5, 0.5, 0.5));
        addChild(text);
    }

}
