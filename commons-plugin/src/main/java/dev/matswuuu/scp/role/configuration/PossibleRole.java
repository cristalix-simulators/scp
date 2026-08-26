package dev.matswuuu.scp.role.configuration;

import java.util.Set;

public record PossibleRole(double percent, Set<String> roles, boolean overflowTarget) {

    public PossibleRole(double percent, Set<String> roles) {
        this(percent, roles, false);
    }

}
