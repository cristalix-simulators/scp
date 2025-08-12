package dev.matswuuu.scp.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.SCP914State;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class SCP914UpdatePayload {

    UUID id;
    SCP914State state;

}
