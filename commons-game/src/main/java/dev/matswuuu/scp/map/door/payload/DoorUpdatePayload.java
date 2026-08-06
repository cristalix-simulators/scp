package dev.matswuuu.scp.map.door.payload;

import lombok.Value;

import java.util.UUID;

@Value
public class DoorUpdatePayload {

    UUID id;
    String text;

}
