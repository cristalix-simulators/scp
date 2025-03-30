package dev.matswuuu.scp.item;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public class VItem {

    public static final String ID = "id";
    public static final String NAME = "name";
    public static final String TYPE = "type";

    String name;

    public String getId() {
        return name;
    }

}
