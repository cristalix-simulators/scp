package dev.matswuuu.scp.config.donate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.Set;

@Data
public class DonateConfig {

    @Min(0)
    @Max(1)
    private double globalDiscount;
    private Set<DonateProductProperties> products;

}
