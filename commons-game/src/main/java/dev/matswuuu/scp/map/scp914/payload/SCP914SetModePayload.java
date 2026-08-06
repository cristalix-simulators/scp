package dev.matswuuu.scp.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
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

    public SCP914Mode getMode() {
        return SCP914Mode.valueOf(mode);
    }

}
