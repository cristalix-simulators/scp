package dev.matswuuu.scp.game.map.scp914.payload;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.map.scp914.payload.SCP914AddStructure;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import org.bukkit.util.Vector;

import java.util.UUID;

@JsonPayload
public class JsonSCP914AddStructure extends SCP914AddStructure {

    public JsonSCP914AddStructure(UUID id,
                                  Object control,
                                  Object inputLabel,
                                  Object outputLabel) {
        super(id, control, inputLabel, outputLabel);
    }

}
