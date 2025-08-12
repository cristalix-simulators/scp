package dev.matswuuu.scp.map.elevator;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.WorldButton;
import lombok.Value;

@Value
public class ElevatorFloor {

    ElevatorButton callButton;
    WorldButton controlButton;

    public void setFloor(int floor) {
        callButton.setFloor(floor);
    }

    public void setText(String text) {
        callButton.setButtonText(text);
    }

}
