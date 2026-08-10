package dev.matswuuu.scp.role.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Set;

@Data
public class RoleConfig {

    private Collection<Role> roles;
    private Set<PossibleRole> possibleRoles;
    /**
     * Число матчей, за которое будут смотреться последние
     * игры на каждой роли
     */
    private int lastMatch;
    /**
     * Число с количеством игр, при котором будет учитываться вин рейт
     */
    private int minMatch;
    /**
     * Вес винрейта в приоритете роли
     */
    private double weight = 75.0;

}
