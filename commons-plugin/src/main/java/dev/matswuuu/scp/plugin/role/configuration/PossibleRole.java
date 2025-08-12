package dev.matswuuu.scp.plugin.role.configuration;

import lombok.Value;

import java.util.Set;

public record PossibleRole(double percent, Set<String> roles) {

}
