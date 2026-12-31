package dev.matswuuu.scp.permission;

import lombok.Data;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
public class PermissionConfig {

    private Map<UUID, Set<String>> permissions = Collections.emptyMap();

    private Set<String> globalPermissions = Collections.emptySet();

}
