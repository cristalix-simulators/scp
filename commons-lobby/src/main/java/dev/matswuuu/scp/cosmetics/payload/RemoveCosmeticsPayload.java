package dev.matswuuu.scp.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RequiredArgsConstructor
public class RemoveCosmeticsPayload {

    CosmeticsType type;

}
