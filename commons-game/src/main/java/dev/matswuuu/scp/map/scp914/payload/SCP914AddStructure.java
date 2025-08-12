package dev.matswuuu.scp.map.scp914.payload;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class SCP914AddStructure {

    UUID id;
    Object control;
    Object inputLabel;
    Object outputLabel;

    @Value
    public static class Object {

        double[] pos;
        int rotation;

    }

}
