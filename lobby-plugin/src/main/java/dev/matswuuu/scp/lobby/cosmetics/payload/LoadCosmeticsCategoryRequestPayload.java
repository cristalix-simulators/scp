package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@BufferPayload
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadCosmeticsCategoryRequestPayload {

    String categoryName;

}
