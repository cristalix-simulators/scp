package dev.matswuuu.scp.game.map.elevator.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.UUID;

@JsonPayload
@Value
public class ElevatorUpdatePayload {

    String id;
    int currentFloor;

}
