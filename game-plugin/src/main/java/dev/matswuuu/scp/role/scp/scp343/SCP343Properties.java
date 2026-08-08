package dev.matswuuu.scp.role.scp.scp343;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class SCP343Properties {

    @Min(1)
    private int radius;
    @Min(1)
    private double heal;
    @Min(1)
    private int updateIntervalTicks;

}
