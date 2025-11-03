package dev.matswuuu.scp.map.build.payload;

import dev.matswuuu.scp.util.Pos;
import lombok.Value;

import java.util.Set;

@Value
public class BuildStructurePreviewPayload {

    String schemeId;
    Set<Pos> blocks;

}
