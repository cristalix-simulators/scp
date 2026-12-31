package dev.matswuuu.scp.map.build.payload;

import dev.matswuuu.scp.util.Pos;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenBuildSchemeSelectionPayload {

    List<SchemeData> schemes;

    @Builder
    @Value
    public static class SchemeData {

        String id;
        String zone;
        String localizedName;
        String previewImage;

    }

}
