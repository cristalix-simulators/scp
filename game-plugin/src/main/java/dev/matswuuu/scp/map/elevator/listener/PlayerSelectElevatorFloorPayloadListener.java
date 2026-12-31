package dev.matswuuu.scp.map.elevator.listener;

import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.elevator.payload.PlayerSelectElevatorFloorPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSelectElevatorFloorPayloadListener
        implements PayloadListener<PlayerSelectElevatorFloorPayload> {

    ElevatorService elevatorService;

    @Override
    public String getChannel() {
        return SCPChannel.ELEVATOR_MENU_SELECT_TARGET;
    }

    @Override
    public void onMessage(Player player, PlayerSelectElevatorFloorPayload payload) {
        var elevator = elevatorService.getElevator(player);
        // If player left elevator
        if (elevator == null) return;

        var targetFloor = payload.getFloor();
        var maxFloor = elevator.getStructures().size();
        if (targetFloor < 0 || targetFloor >= maxFloor) return;

        elevatorService.moveElevator(elevator, targetFloor);
    }

}
