package dev.matswuuu.scp.map.build.payload;

import dev.matswuuu.scp.util.Pos;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BuildSchemeSelectPayload {

    String schemeId;

}
