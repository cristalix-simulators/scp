package dev.matswuuu.scp.cosmetics.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Value
public class LoadCosmeticsCategoryRequestPayload {

    String categoryName;

}
