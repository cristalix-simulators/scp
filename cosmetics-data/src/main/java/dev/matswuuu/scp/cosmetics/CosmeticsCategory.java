package dev.matswuuu.scp.cosmetics;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CosmeticsCategory {

    String name;
    CosmeticsType type;
    List<CosmeticsItem> items;

}
