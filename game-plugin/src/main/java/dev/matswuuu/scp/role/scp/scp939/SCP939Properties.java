package dev.matswuuu.scp.role.scp.scp939;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SCP939Properties {

    @Min(1)
    private int glowDistance;
    @Min(1)
    private int updateIntervalTicks;

}
