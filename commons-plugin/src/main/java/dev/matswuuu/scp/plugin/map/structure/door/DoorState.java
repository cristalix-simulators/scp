package dev.matswuuu.scp.plugin.map.structure.door;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum DoorState {
    CLOSED(Material.IRON_BLOCK, SCPi18n.SCP_GAME_MAP_DOOR_OPEN),
    OPEN(Material.AIR, SCPi18n.SCP_GAME_MAP_DOOR_CLOSE);

    Material material;
    String text;
}
