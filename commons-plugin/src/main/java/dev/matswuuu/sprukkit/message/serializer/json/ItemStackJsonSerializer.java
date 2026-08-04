package dev.matswuuu.sprukkit.message.serializer.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import gg.cristalix.wada.transfer.ModTransfer;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
public class ItemStackJsonSerializer extends JsonSerializer<ItemStack> {

    @Override
    public void serialize(ItemStack value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        var buffer = new ModTransfer().writeItem(value).getBuffer();
        var bytes = new byte[buffer.readableBytes()];
        buffer.getBytes(buffer.readerIndex(), bytes);
        gen.writeBinary(bytes);
    }

}
