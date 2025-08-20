package dev.matswuuu.scp.plugin.cosmetics.data;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CosmeticsData {

    Set<String> purchased = new HashSet<>();
    Map<CosmeticsType, String> selected = new EnumMap<>(CosmeticsType.class);

}
