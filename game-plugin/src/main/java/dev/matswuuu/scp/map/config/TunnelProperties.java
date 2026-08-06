package dev.matswuuu.scp.map.config;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Map;

@Data
public class TunnelProperties {

    public static final String BOX_ID = "tunnel-reborn";

    @NotEmpty
    private Map<String, String> rebornRoles;
    @NotEmpty
    private Map<String, String> tiedRebornRoles;

}
