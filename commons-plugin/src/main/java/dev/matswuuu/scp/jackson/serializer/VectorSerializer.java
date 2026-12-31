package dev.matswuuu.scp.jackson.serializer;

import org.bukkit.util.Vector;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class VectorSerializer extends ValueSerializer<Vector> {

    @Override
    public void serialize(Vector value,
                          JsonGenerator gen,
                          SerializationContext ctxt) throws JacksonException {
        gen.writeStartObject();
        gen.writeNumberProperty("x", value.getX());
        gen.writeNumberProperty("y", value.getY());
        gen.writeNumberProperty("z", value.getZ());
        gen.writeEndObject();
    }

}