package dev.matswuuu.sprukkit.wada.menu.top.configuration;

import gg.cristalix.wada.component.menu.top.builder.FieldDataBuilder;
import gg.cristalix.wada.component.menu.top.data.FieldData;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopFieldProperties {

    String key;
    String displayName;
    List<TopFilterProperties> statOptions = List.of();
    List<TopFilterProperties> typeOptions = List.of();
    int defaultStatIndex;
    int defaultTypeIndex;

    public FieldData toFieldData() {
        var builder = new FieldDataBuilder()
                .setKey(key)
                .setDisplayName(displayName)
                .setDefaultIndexStatistics(defaultStatIndex)
                .setDefaultIndexType(defaultTypeIndex);

        statOptions.forEach(opt -> builder.addFilter(opt.getKey(), opt.getDisplayName()));
        typeOptions.forEach(opt -> builder.addMode(opt.getKey(), opt.getDisplayName()));

        return builder.build();
    }

}