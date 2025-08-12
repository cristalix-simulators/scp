package dev.matswuuu.scp.plugin.role.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@ConfigurationProperties("scp.role")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleConfiguration {

    Collection<Role> roles;
    Set<PossibleRole> possibleRoles;
    /**
     * Число матчей, за которое будут смотреться последние
     * игры на каждой роли
     */
    int lastMatch;
    /**
     * Число с количеством игр, при котором будет учитываться вин рейт
     */
    int minMatch;

}
