package dev.matswuuu.scp.plugin.map.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.bukkit.util.Vector;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class VectorSerializer extends JsonSerializer<Vector> {

    @Override
    public void serialize(Vector vector,
                          JsonGenerator gen,
                          SerializerProvider provider) throws IOException {
        gen.writeStartObject();
        gen.writeNumberField("x", vector.getX());
        gen.writeNumberField("y", vector.getY());
        gen.writeNumberField("z", vector.getZ());
        gen.writeEndObject();
    }

}