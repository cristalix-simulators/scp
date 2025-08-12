package dev.matswuuu.scp.game.map.elevator.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import lombok.*;
import lombok.experimental.FieldDefaults;

@BufferPayload
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@Data
public class PlayerSelectElevatorFloorPayload {

    int floor;

}
