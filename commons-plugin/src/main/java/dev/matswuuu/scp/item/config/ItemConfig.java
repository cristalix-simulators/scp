package dev.matswuuu.scp.item.config;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class ItemConfig {

    @NotEmpty
    private Collection<ItemDefinition> items = new HashSet<>();

    public Map<String, ItemDefinition> getItems() {
        return items.stream()
                .collect(Collectors.toMap(ItemDefinition::getName, item -> item));
    }

}
