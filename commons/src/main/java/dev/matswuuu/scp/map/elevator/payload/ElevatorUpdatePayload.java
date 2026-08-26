package dev.matswuuu.scp.map.elevator.payload;

import lombok.Value;

@Value
public class ElevatorUpdatePayload {

    String id;
    int currentFloor;
    int targetFloor;
    boolean locked;
    long restingUntil;

}
