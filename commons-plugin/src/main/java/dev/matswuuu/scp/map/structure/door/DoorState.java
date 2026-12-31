package dev.matswuuu.scp.map.structure.door;

import dev.matswuuu.scp.SCPi18n;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor
public enum DoorState {
    CLOSED(Material.IRON_BLOCK, SCPi18n.SCP_GAME_MAP_DOOR_OPEN),
    OPEN(Material.AIR, SCPi18n.SCP_GAME_MAP_DOOR_CLOSE);

    private final Material material;
    private final String text;
}
