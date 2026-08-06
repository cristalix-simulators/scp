package dev.matswuuu.scp.map.elevator.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@Data
public class PlayerSelectElevatorFloorPayload {

    int floor;

}
