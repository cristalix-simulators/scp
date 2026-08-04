package dev.matswuuu.sprukkit.mapper.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.configuration.bukkit.ItemStackProperties;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class ItemStackDeserializer extends JsonDeserializer<ItemStack> {

    @Override
    public ItemStack deserialize(JsonParser jsonParser,
                                 DeserializationContext context) throws IOException {
        var mapper = (ObjectMapper) jsonParser.getCodec();
        var node = mapper.<JsonNode>readTree(jsonParser);
        var itemStackProperties = mapper.treeToValue(node, ItemStackProperties.class);
        return itemStackProperties.getItemStack();
    }

}
