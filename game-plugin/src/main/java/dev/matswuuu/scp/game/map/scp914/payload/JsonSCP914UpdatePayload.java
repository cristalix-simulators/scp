package dev.matswuuu.scp.game.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.SCP914State;
import dev.matswuuu.scp.map.scp914.payload.SCP914UpdatePayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.UUID;

@JsonPayload
public class JsonSCP914UpdatePayload extends SCP914UpdatePayload {

    public JsonSCP914UpdatePayload(UUID id, SCP914State state) {
        super(id, state);
    }

}
