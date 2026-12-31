package dev.matswuuu.scp.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.Currency;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class UpdateCosmeticsMenuPayload {

    Set<String> purchased;
    Map<CosmeticsType, String> selected;
    Map<String, Integer> balanceMap;

}
