package dev.matswuuu.scp.map.scp914.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class SCP914StartPayload {

    UUID id;

    public SCP914StartPayload(UUID id) {
        this.id = id;
    }

}
