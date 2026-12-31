package dev.matswuuu.scp.jackson.deserializer;

import org.bukkit.util.Vector;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import java.io.IOException;

public class VectorDeserializer extends ValueDeserializer<Vector> {

    @Override
    public Vector deserialize(JsonParser parser, DeserializationContext context) {
        JsonNode node = parser.readValueAsTree();

        if (node.isArray()) {
            return new Vector(
                    node.get(0).asDouble(),
                    node.get(1).asDouble(),
                    node.get(2).asDouble()
            );
        }

        if (node.isObject()) {
            return new Vector(
                    node.get("x").asDouble(),
                    node.get("y").asDouble(),
                    node.get("z").asDouble()
            );
        }

        return (Vector) context.handleUnexpectedToken(Vector.class, parser);
    }

}
