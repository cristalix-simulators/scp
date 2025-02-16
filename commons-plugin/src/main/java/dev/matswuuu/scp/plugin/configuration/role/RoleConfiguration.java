package dev.matswuuu.scp.plugin.configuration.role;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@ConfigurationProperties("scp.role")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleConfiguration {

    Collection<Role> roles;
    /**
     * Число матчей, за которое будут смотреться последние
     * игры на каждой роли
     */
    int lastMatch;

}
