package dev.matswuuu.scp.map.build;

import dev.matswuuu.scp.util.Pos;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Set;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Structure {

    UUID id = UUID.randomUUID();
//    String schemeId;
    Set<Pos> blocks;

}
