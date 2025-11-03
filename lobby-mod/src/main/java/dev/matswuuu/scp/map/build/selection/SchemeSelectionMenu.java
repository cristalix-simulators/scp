package dev.matswuuu.scp.map.build.selection;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.element.CloseText;
import dev.matswuuu.scp.map.build.payload.OpenBuildSchemeSelectionPayload;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public class SchemeSelectionMenu extends GuiScreenResize<VerticalLayout> {

    VerticalScrollView<GridLayout> schemeScroll;

    public SchemeSelectionMenu(List<OpenBuildSchemeSelectionPayload.SchemeData> schemes) {
        super(new VerticalLayout());

        // Header
        val title = new Text(SCPi18n.SCP_MAP_BUILD_SELECTION_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .addChild(title, closeText);

        // Scroll
        schemeScroll = new VerticalScrollView<>(GridLayout.class);
        val layout = schemeScroll.getLayout()
                .setColumns(3)
                .setRows(2)
                .setSpacing(10);
        schemeScroll.getHandle()
                .setColor(Palette.GREY_62);
        schemeScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val x = 326 * layout.getColumns() + layout.getHorizontalSpacing() * (layout.getColumns() - 1);
        val y = 184 * layout.getRows() + layout.getVerticalSpacing() * (layout.getRows() - 1);
        header.setSize(new V3(x + 14, 16));
        schemeScroll.setSize(new V3(x, y));
        val schemeScrollWrapper = new Container()
                .setSize(new V3(x + 14, y))
                .addChild(schemeScroll);

        val zones = new ArrayList<String>();
        for (val schemeData : schemes) {
            val zone = schemeData.getZone();
            if (!zones.contains(zone)) {
                zones.add(zone);
            }

            val element = new SchemeElement(schemeData);
            schemeScroll.addChild(element);
        }

        val zoneNames = zones.stream()
                .map(zone -> String.format(I18nPattern.ZONE_NAME, zone))
                .collect(Collectors.toList());
        val zoneDropDown = new DropDownList(zoneNames);
        zoneDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            val selectedZone = zones.get(event.getIndex());

            for (val schemeElement : schemeScroll.getChildren(SchemeElement.class)) {
                val zone = schemeElement.getSchemeData().getZone();
                schemeElement.setEnabled(selectedZone.equals(zone));
            }
        });
        zoneDropDown.fireEvent(new DropDownListSelectEvent(zoneDropDown, zoneDropDown.getElement(0), 0));

        val controlBlock = new Container()
                .setSize(new V3(x + 14, 38))
                .addChild(zoneDropDown);

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(header, controlBlock, schemeScrollWrapper);
    }

}
