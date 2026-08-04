package dev.matswuuu.sprukkit.wada.menu.donate.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@JsonComponent
public class ItemAmountDeserializer extends JsonDeserializer<ItemAmount> {

    private static final Map<String, Class<?>> CLASS_MAP = new HashMap<>();

    static {
        CLASS_MAP.put("dropDown", DropDownItemAmount.class);
        CLASS_MAP.put("input", InputItemAmount.class);
    }

    @Override
    public ItemAmount deserialize(JsonParser jsonParser,
                                  DeserializationContext context) throws IOException {
        var mapper = (ObjectMapper) jsonParser.getCodec();
        var node = mapper.<ObjectNode>readTree(jsonParser);
        var type = node.remove("type").asText();

        try {
            var clazz = CLASS_MAP.containsKey(type) ? CLASS_MAP.get(type) : Class.forName(type);
            return (ItemAmount) mapper.treeToValue(node, clazz);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Unknown class: " + type, e);
        }
    }

}