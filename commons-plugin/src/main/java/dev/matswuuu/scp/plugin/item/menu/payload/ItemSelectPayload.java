package dev.matswuuu.scp.plugin.item.menu.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@BufferPayload
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ItemSelectPayload {

    String itemName;

}
