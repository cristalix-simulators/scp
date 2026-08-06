package dev.matswuuu.scp.item.menu.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ItemSelectPayload {

    String itemName;

}
