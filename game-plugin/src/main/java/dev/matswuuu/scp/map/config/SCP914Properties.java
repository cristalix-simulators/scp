package dev.matswuuu.scp.map.config;

import dev.matswuuu.scp.map.scp914.SCP914Mode;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SCP914Properties {

    @NotEmpty
    private Map<String, Map<SCP914Mode, List<SCP914ProductProperties>>> recipes;

}
