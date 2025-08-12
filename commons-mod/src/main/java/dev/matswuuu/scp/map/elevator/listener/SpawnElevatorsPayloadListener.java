package dev.matswuuu.scp.map.elevator.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.elevator.Elevator;
import dev.matswuuu.scp.map.elevator.ElevatorButton;
import dev.matswuuu.scp.map.elevator.ElevatorFloor;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.map.elevator.payload.ElevatorsSpawnPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SpawnElevatorsPayloadListener implements PayloadListener<ElevatorsSpawnPayload> {

    ElevatorService elevatorService;

    private ElevatorButton spawnCallButton(ElevatorsSpawnPayload.CallButtonDTO payload) {
        val pos = payload.getPos().add(0, 0.5, 0);
        val rotation = payload.getRotation();
        val button = new ElevatorButton();
        button.setPos(pos, rotation);
        WorldContext.add(button);
        return button;
    }

    private WorldButton spawnControlButton(ElevatorsSpawnPayload.ControlButtonDTO payload) {
        val pos = payload.getPos();
        val rotation = payload.getRotation();
        val button = new WorldButton(SCPi18n.SCP_MAP_ELEVATOR_CHOOSE_FLOOR);
        button.setPos(pos, rotation);

        WorldContext.add(button);
        return button;
    }

    @Override
    public Class<ElevatorsSpawnPayload> getObjectType() {
        return ElevatorsSpawnPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.SPAWN_ELEVATORS;
    }

    @Override
    public void onMessageReceived(ElevatorsSpawnPayload payload) {
        for (val elevatorDTO : payload.getElevators()) {
            val floors = new ArrayList<ElevatorFloor>();
            for (val floorDTO : elevatorDTO.getFloors()) {
                val callButton = spawnCallButton(floorDTO.getCallButton());
                val controlButton = spawnControlButton(floorDTO.getControlButton());
                val floor = new ElevatorFloor(callButton, controlButton);
                floors.add(floor);
            }

            val elevator = new Elevator(elevatorDTO.getId(), floors);
            elevatorService.addElevator(elevator);
        }
    }

}
