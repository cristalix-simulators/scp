package dev.matswuuu.scp.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class RemoveCosmeticsPayload {

    CosmeticsType type;

}
