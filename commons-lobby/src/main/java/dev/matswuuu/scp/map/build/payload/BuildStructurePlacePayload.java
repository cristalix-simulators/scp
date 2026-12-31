package dev.matswuuu.scp.map.build.payload;

import dev.matswuuu.scp.util.Pos;
import lombok.*;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BuildStructurePlacePayload {

    Pos pos;
    int rotation;

}
