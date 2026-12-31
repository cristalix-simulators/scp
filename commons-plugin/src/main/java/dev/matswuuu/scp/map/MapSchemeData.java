package dev.matswuuu.scp.map;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MapSchemeData {

    String name;
    String path;
    String previewImagePath;

}
