package dev.matswuuu.scp.tab.payload;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class TabUpdatePayload {

    Map<String, Integer> groups;
    Set<UUID> players;

}
