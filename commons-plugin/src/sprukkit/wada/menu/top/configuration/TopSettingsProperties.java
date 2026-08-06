package dev.matswuuu.sprukkit.wada.menu.top.configuration;

import gg.cristalix.wada.component.menu.top.data.TopSetting;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Validated
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopSettingsProperties {

    List<TopFieldProperties> fields = List.of();
    List<TopFilterProperties> timeFilters = List.of();
    int defaultIndexTime;

    Set<UUID> hiddenPlayers = Set.of();
    @NotBlank
    String collectionName;
    @Min(1)
    int limit;

    public TopSetting toTopSetting() {
        var fields = this.fields.stream().map(TopFieldProperties::toFieldData).toList();
        var timeFilters = this.timeFilters.stream().map(TopFilterProperties::toFilterData).toList();
        return new TopSetting(fields, timeFilters, defaultIndexTime);
    }

    @Nullable
    public TopFieldProperties getField(String key) {
        if (key == null) return null;
        return fields.stream()
                .filter(v -> v.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public TopFilterProperties getTimeFilter(String key) {
        if (key == null) return null;
        return timeFilters.stream()
                .filter(v -> v.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public TopFilterProperties getStatistics(@NotNull TopFieldProperties field, String key) {
        if (key == null) return null;
        return field.getStatOptions().stream()
                .filter(v -> v.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public TopFilterProperties getType(@NotNull TopFieldProperties field, String key) {
        if (key == null) return null;
        return field.getTypeOptions().stream()
                .filter(v -> v.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    @NotNull
    public TopFieldProperties getRequiredField(@NotNull String key) {
        var field = getField(key);
        Validate.notNull(field, "field not found %s".formatted(key));
        return field;
    }

    @NotNull
    public TopFilterProperties getRequiredTimeFilter(@NotNull String key) {
        var timeFilter = getTimeFilter(key);
        Validate.notNull(timeFilter, "time filter not found %s".formatted(key));
        return timeFilter;
    }

    @NotNull
    public TopFilterProperties getRequiredStatistics(@NotNull TopFieldProperties field, @NotNull String key) {
        var statistics = getStatistics(field, key);
        Validate.notNull(statistics, "statistics not found %s".formatted(key));
        return statistics;
    }

    @NotNull
    public TopFilterProperties getRequiredType(@NotNull TopFieldProperties field, @NotNull String key) {
        var type = getType(field, key);
        Validate.notNull(type, "type not found %s".formatted(key));
        return type;
    }

}
