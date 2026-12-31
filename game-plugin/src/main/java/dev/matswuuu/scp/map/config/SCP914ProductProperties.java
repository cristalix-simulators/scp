package dev.matswuuu.scp.map.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SCP914ProductProperties {

    @NotBlank
    private String itemName;
    @Positive
    private double probability = 1;

}
