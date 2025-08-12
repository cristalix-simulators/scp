package dev.matswuuu.scp.map.elevator.payload;

import gg.cristalix.enginex.math.V3;
import lombok.Value;

import java.util.List;
import java.util.Set;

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

        CallButtonDTO callButton;
        ControlButtonDTO controlButton;

    }

    @Value
    public static class CallButtonDTO {

        V3 pos;
        int rotation;

    }

    @Value
    public static class ControlButtonDTO {

        V3 pos;
        int rotation;

    }

}