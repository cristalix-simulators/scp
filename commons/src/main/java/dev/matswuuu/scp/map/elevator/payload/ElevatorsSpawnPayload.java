package dev.matswuuu.scp.map.elevator.payload;

import lombok.Value;

import java.util.List;
import java.util.Set;

@Value
public class ElevatorsSpawnPayload {

    Set<Elevator> elevators;

    @Value
    public static class Elevator {

        String id;
        List<Floor> floors;

    }

    @Value
    public static class Floor {

        CallButton callButton;
        ControlButton controlButton;

    }

    @Value
    public static class CallButton {

        double[] pos;
        int rotation;

    }

    @Value
    public static class ControlButton {

        double[] pos;
        int rotation;

    }

}