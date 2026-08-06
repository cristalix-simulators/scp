package dev.matswuuu.scp.item.camouflage;

import com.google.gson.annotations.Expose;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionChoosePayload;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionMenuPayload;
import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.role.RoleData;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;

public class CamouflageRoleSelectionMenu extends GuiScreenResize<CarvedRectangle> {

    public CamouflageRoleSelectionMenu(List<RoleData> roles) {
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
            val roleElement = getRoleElement(role);
            roleScroll.addChild(roleElement);
        }

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setSize(roleScroll.getSize().add(new V3(28 + 14, 28)))
                .setColor(Palette.GREY_DARK_62)
                .addChild(roleScroll);
    }

    public static void init() {
        MessageService.registerListener(
                CamouflageSelectionMenuPayload.class, SCPChannel.CAMOUFLAGE_SELECTION_OPEN,
                payload -> {
                    if (Enginex.getCurrentScreen() != null) return;
                    val menu = new CamouflageRoleSelectionMenu(payload.getRoles());
                    menu.open();
                }
        );
    }

    private Button getRoleElement(RoleData role) {
        val name = role.getName();
        val roleHead = new PlayerHead(role.getModel())
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        val roleElement = new Button(ButtonColor.GRAY_62)
                .setSize(new V3(64, 64))
                .addChild(roleHead)
                .setTooltip(String.format(I18nPattern.ROLE_NAME, name));

        roleElement.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new CamouflageSelectionChoosePayload(name);
            MessageService.get().sendJson(SCPChannel.CAMOUFLAGE_SELECTION_CHOOSE, payload);
            close();
        });

        return roleElement;
    }

}
