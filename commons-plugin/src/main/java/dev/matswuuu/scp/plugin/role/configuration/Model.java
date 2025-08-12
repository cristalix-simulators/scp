package dev.matswuuu.scp.plugin.role.configuration;

import lombok.Value;
import org.bukkit.util.Vector;
import ru.cristalix.core.datasync.EntityScaleData;

import java.util.Collections;
import java.util.Map;

/**
 * @param path It may be a URL with skin (.png) or path to model (.model)
 */
public record Model(String path,
                    Vector scale,
                    Map<String, Long> animations) {

    public EntityScaleData entityScale() {
        return scale == null ? null : new EntityScaleData(scale.getX(), scale.getY(), scale.getZ());
    }

    public Map<String, Long> animations() {
        return animations == null ? Collections.emptyMap() : animations;
    }

}
