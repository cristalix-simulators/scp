package dev.matswuuu.scp.map.elevator.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.map.elevator.ElevatorService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ElevatorUpdatePayloadListener implements PayloadListener<JsonObject> {

    ElevatorService elevatorService;

    @Override
    public Class<JsonObject> getObjectType() {
        return JsonObject.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ELEVATOR_UPDATE;
    }

    @Override
    public void onMessageReceived(JsonObject payload) {
        val id = payload.get("id").getAsString();
        val currentFloor = payload.get("currentFloor").getAsInt();
        val elevator = elevatorService.getElevator(id);
        elevator.setFloor(currentFloor);
    }

}
