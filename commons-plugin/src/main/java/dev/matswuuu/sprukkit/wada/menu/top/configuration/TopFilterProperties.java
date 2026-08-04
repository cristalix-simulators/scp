package dev.matswuuu.sprukkit.wada.menu.top.configuration;

import gg.cristalix.wada.component.menu.top.builder.FilterDataBuilder;
import gg.cristalix.wada.component.menu.top.data.FilterData;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Nullable;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.Map;

@Validated
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopFilterProperties {

    String key;
    String displayName;

    @NotNull
    String format;
    Map<String, String> path;
    @Nullable
    Duration dataPeriod;

    public FilterData toFilterData() {
        return new FilterDataBuilder()
                .setKey(key)
                .setDisplayName(displayName)
                .build();
    }

}
