package dev.matswuuu.scp.cosmetics.particle.payload;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class ParticleCosmeticsAddPayload {

    int entityId;
    Set<String> particles;

}
