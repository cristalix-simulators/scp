package dev.matswuuu.scp.game.map.elevator.payload;

import dev.matswuuu.scp.game.map.elevator.Elevator;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class ElevatorControlMenuOpenPayload {

    int maxFloor;
    int currentFloor;

}
