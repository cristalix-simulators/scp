package dev.matswuuu.scp.tab.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class TabUpdatePayload {

    Map<String, Integer> groups;

}
