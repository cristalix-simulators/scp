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
        update(0, 0);
    }

    public void update(int currentFloor, int targetFloor) {
        update(currentFloor, targetFloor, false, 0L);
    }

    public void update(int currentFloor, int targetFloor, boolean locked, long restingUntil) {
        var resting = restingUntil > System.currentTimeMillis();
        for (var i = 0; i < floors.size(); i++) {
            String text;
            String direction = "";
            boolean active = false;
            if (locked) {
                text = SCPi18n.SCP_MAP_ELEVATOR_LOCKED;
            } else if (currentFloor == i && currentFloor != targetFloor) {
                text = SCPi18n.SCP_MAP_ELEVATOR_BUSY;
            } else if (currentFloor == i && currentFloor == targetFloor && resting) {
                text = SCPi18n.SCP_MAP_ELEVATOR_RESTING;
            } else if (currentFloor == i) {
                text = SCPi18n.SCP_MAP_ELEVATOR_ARRIVED;
            } else if (currentFloor < targetFloor) {
                text = SCPi18n.SCP_MAP_ELEVATOR_MOVING;
                direction = "\uE431";
            } else if (currentFloor > targetFloor) {
                text = SCPi18n.SCP_MAP_ELEVATOR_MOVING;
                direction = "\uE432";
            } else {
                text = SCPi18n.SCP_MAP_ELEVATOR_CALL;
                active = true;
            }

            val floor = floors.get(i);
            floor.setFloor(currentFloor, direction);
            floor.setText(text);
            floor.setActive(active);
        }
    }

}
