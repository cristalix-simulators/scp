package dev.matswuuu.scp.lobby.map.build;

import dev.matswuuu.scp.util.Pos;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BuildStructure {

    String schemeId;
    String type;
    Pos pos;
    int rotation;

    @Transient
    Set<Pos> blocks;

}
