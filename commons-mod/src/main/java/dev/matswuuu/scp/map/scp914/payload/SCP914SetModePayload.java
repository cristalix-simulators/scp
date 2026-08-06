package dev.matswuuu.scp.map.scp914.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class SCP914SetModePayload {

    UUID id;
    String mode;

    public SCP914SetModePayload(UUID id, String mode) {
        this.id = id;
        this.mode = mode;
    }

}