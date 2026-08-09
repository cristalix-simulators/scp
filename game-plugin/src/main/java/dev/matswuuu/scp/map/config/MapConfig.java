package dev.matswuuu.scp.map.config;

import dev.matswuuu.scp.game.configuration.GameConfig;
import dev.matswuuu.scp.role.scp.scp035.SCP035Properties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MapConfig {

    @NotBlank
    private String defaultMap;
    private ItemHolderProperties itemHolder;
    private DoorProperties door;
    private SCP914Properties scp914;
    private TunnelProperties tunnel;
    private WarheadProperties warhead;
    private SCP035Properties scp035;

}
