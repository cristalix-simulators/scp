package dev.matswuuu.scp.game.map.door.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.UUID;

@JsonPayload
@Value
public class DoorUpdatePayload {

    UUID id;
    String text;

}
