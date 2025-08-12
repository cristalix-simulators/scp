package dev.matswuuu.scp.game.map.elevator.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@JsonPayload
@Value
public class ElevatorsSpawnPayload {

    Set<ElevatorDTO> elevators;

    @Value
    public static class ElevatorDTO {

        String id;
        List<Floor> floors;

    }

    @Value
    public static class Floor {

        CallBannerDTO callButton;
        ControlButtonDTO controlButton;

    }

    @Value
    public static class CallBannerDTO {

        Vector pos;
        int rotation;

    }

    @Value
    public static class ControlButtonDTO {

        Vector pos;
        int rotation;

    }

}