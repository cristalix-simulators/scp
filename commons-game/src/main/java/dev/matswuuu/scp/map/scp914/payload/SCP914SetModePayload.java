package dev.matswuuu.scp.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SCP914SetModePayload {

    private UUID id;
    private String mode;

    public SCP914Mode getMode() {
        return SCP914Mode.valueOf(mode);
    }

}
