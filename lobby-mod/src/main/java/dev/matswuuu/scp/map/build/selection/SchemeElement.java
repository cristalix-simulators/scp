package dev.matswuuu.scp.map.build.selection;

import dev.matswuuu.scp.map.build.payload.BuildSchemeSelectPayload;
import dev.matswuuu.scp.map.build.payload.OpenBuildSchemeSelectionPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchemeElement extends Button {

    OpenBuildSchemeSelectionPayload.SchemeData schemeData;

    public SchemeElement(OpenBuildSchemeSelectionPayload.SchemeData schemeData) {
        this.schemeData = schemeData;

        val nameText = new Text(schemeData.getLocalizedName())
                .setAutoSkip(280)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setSize(new V3(326, 10 * 2 + (20 * nameText.getLines().length)))
                .setColor(Palette.BLACK_62)
                .addChild(nameText);

        val image = new Image()
                .setTexture(schemeData.getPreviewImage())
                .addChild(nameCarved);

        setButtonColor(ButtonColor.GRAY_62);
        setSize(new V3(326, 184));
        addChild(image);

        registerEvent(ButtonLeftActionEvent.class, event -> {
            Enginex.getCurrentScreen().close();

            val payload = new BuildSchemeSelectPayload(schemeData.getId());
            MessageService.get().sendJson(SCPChannel.SELECT_SCHEME, payload);
        });
    }

}
