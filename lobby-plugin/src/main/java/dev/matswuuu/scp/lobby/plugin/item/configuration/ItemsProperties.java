package dev.matswuuu.scp.lobby.plugin.item.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.*;
import java.util.stream.Collectors;

//@ConfigurationProperties("scp.item")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemsProperties {

    Collection<ItemDefinition> items = new HashSet<>();

    PropertiesReader propertiesReader;
    ObjectMapper objectMapper;

    @PostConstruct
    @SneakyThrows
    public void init() {
        var itemsJson = propertiesReader.getJsonArray("scp", "item");
        for (var json : itemsJson) {
            var itemClass = Class.forName(json.getAsJsonObject().get("class").getAsString());
            var itemDefinition = objectMapper.readValue(json.toString(), itemClass);
            items.add((ItemDefinition) itemDefinition);
        }
    }

    public Map<String, ItemDefinition> getItems() {
        return items.stream()
                .collect(Collectors.toMap(ItemDefinition::getName, item -> item));
    }

}
