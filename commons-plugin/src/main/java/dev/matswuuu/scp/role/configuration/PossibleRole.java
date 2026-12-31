package dev.matswuuu.scp.role.configuration;

import lombok.Data;

import java.util.Objects;
import java.util.Set;

@Data
public class PossibleRole {

    private double percent;
    private Set<String> roles;
    private boolean overflowTarget;

}
