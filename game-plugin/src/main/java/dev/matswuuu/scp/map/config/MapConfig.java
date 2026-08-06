package dev.matswuuu.scp.map.config;

import dev.matswuuu.scp.arena.timer.configuration.TimerProperties;
import dev.matswuuu.scp.game.configuration.GameProperties;
import dev.matswuuu.scp.player.rejoin.RejoinProperties;
import dev.matswuuu.scp.role.scp.scp035.SCP035Properties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MapConfig {

    @NotBlank
    private String defaultMap;
    private TimerProperties timer;
    private GameProperties game;
    private ItemHolderProperties itemHolder;
    private SCP914Properties scp914;
    private TunnelProperties tunnel;
    private WarheadProperties warhead;
    private RejoinProperties rejoin;
    private SCP035Properties scp035;

}
