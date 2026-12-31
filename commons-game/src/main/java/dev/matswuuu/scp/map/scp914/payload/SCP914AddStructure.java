package dev.matswuuu.scp.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SCP914AddStructure {

    private UUID id;
    private Object control;

    @Value
    public static class Object {

        double[] pos;
        int rotation;

    }

}
