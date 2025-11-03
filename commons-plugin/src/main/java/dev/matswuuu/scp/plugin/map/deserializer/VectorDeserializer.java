package dev.matswuuu.scp.plugin.map.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import org.bukkit.util.Vector;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class VectorDeserializer extends JsonDeserializer<Vector> {

    @Override
    public Vector deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        var node = parser.getCodec().<JsonNode>readTree(parser);

        if (node.isArray()) {
            return new Vector(
                    node.get(0).asDouble(),
                    node.get(1).asDouble(),
                    node.get(2).asDouble()
            );
        } else if (node.isObject()) {
            return new Vector(
                    node.get("x").asDouble(),
                    node.get("y").asDouble(),
                    node.get("z").asDouble()
            );
        }

        throw new IllegalArgumentException("Invalid json");
    }

}
