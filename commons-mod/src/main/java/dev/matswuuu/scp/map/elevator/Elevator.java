package dev.matswuuu.scp.map.elevator;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Elevator {

    String id;
    List<ElevatorFloor> floors;

    public Elevator(String id, List<ElevatorFloor> floors) {
        this.id = id;
        this.floors = floors;
        setFloor(0);
    }

    public void setFloor(int currentFloor) {
        for (var i = 0; i < floors.size(); i++) {
            val floor = floors.get(i);
            floor.setFloor(currentFloor);
            floor.setText(i == currentFloor ? SCPi18n.SCP_MAP_ELEVATOR_ARRIVED : SCPi18n.SCP_MAP_ELEVATOR_CALL);
        }
    }

}
