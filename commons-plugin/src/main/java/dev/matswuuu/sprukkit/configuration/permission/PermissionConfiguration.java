package dev.matswuuu.sprukkit.configuration.permission;

import dev.matswuuu.sprukkit.permission.configuration.PermissionProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@EnableConfigurationProperties(PermissionProperties.class)
@Configuration
public class PermissionConfiguration {

}
