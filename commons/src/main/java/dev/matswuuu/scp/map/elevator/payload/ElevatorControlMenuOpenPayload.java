package dev.matswuuu.scp.map.elevator.payload;

import lombok.Value;

@Value
public class ElevatorControlMenuOpenPayload {

    int maxFloor;
    int currentFloor;

}
