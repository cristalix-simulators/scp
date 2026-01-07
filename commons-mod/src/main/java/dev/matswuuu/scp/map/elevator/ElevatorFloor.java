package dev.matswuuu.scp.map.elevator;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.WorldObject;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.val;

@EqualsAndHashCode(callSuper = true)
@Value
public class ElevatorFloor extends Container implements WorldObject {

    Text floorText;
    AbstractButton<?> callButton;
    WorldButton controlButton;

    public ElevatorFloor(WorldButton controlButton) {
        this.controlButton = controlButton;

        this.floorText = new Text()
                .setUpperCase(true)
                .setScale(0.16)
                .setColor(Palette.RED_LIGHT)
                .setPosZ(-0.01)
                .setOriginAndAlign(Relative.CENTER);
        val floorCarved = new CarvedRectangle()
                .setSize(new V3(16, 8))
                .setCarveSize(1)
                .setColor(Palette.WORLD_GRAY)
                .setPos(new V3(0, 8))
                .addChild(floorText);

        this.callButton = new WorldButton()
                .setPos(new V3(0, 16))
                .setOriginAndAlign(Relative.TOP);

        setOrigin(new V3(0.5, 0.5, 0.5));
        addChild(floorCarved, callButton);
        val size = new V3(16, 32);
        setSize(size);
        setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
    }

    public void setFloor(int floor, String direction) {
        floorText.setValue(I18n.of(
                SCPi18n.SCP_MAP_ELEVATOR_N_FLOOR, direction + (floor + 1)));
    }

    public void setText(String text) {
        callButton.setText(text);
    }

    public void setActive(boolean active) {
        callButton.setActive(active);
    }

}
