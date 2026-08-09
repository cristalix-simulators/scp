package dev.matswuuu.scp.map.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.bukkit.util.Vector;

import java.util.Map;

@Data
public class TunnelProperties {

    @NotNull
    private Vector pos1;
    @NotNull
    private Vector pos2;
    @NotEmpty
    private Map<String, String> rebornRoles;
    @NotEmpty
    private Map<String, String> tiedRebornRoles;

}
