package dev.matswuuu.scp.map.elevator.listener;

import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.elevator.payload.ElevatorUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ElevatorUpdatePayloadListener implements PayloadListener<ElevatorUpdatePayload> {

    ElevatorService elevatorService;

    @Override
    public Class<ElevatorUpdatePayload> getObjectType() {
        return ElevatorUpdatePayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ELEVATOR_UPDATE;
    }

    @Override
    public void onMessageReceived(ElevatorUpdatePayload payload) {
        val id = payload.getId();
        val currentFloor = payload.getCurrentFloor();
        val targetFloor = payload.getTargetFloor();

        val elevator = elevatorService.getElevator(id);
        elevator.update(currentFloor, targetFloor);
    }

}
