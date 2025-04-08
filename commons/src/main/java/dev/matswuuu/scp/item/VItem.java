package dev.matswuuu.scp.item;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public class VItem {

    public static final String ID = "id";

    String name;

    public String getId() {
        return name;
    }

}
