package dev.matswuuu.scp.target.configuration;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Collection;

@Data
public class TargetEntityConfig {

    @NotEmpty
    private Collection<TargetEntityProperties> entities;

}
