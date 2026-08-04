package dev.matswuuu.sprukkit.modtransfer.bytebuf.handler;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import gg.cristalix.wada.color.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class DefaultHandler {

    @Component
    public static class ByteBufHandler implements ByteBufReader<AdvancedByteBuf>, ByteBufWriter<AdvancedByteBuf> {

        @Override
        public AdvancedByteBuf read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source;
        }

        @Override
        public void write(ByteBufWriteContext context, AdvancedByteBuf source, AdvancedByteBuf byteBuf) {
            byteBuf.writeBytes(source);
        }

    }

    @Component
    public static class ByteHandler implements ByteBufReader<Byte>, ByteBufWriter<Byte> {

        @Override
        public Byte read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readByte();
        }

        @Override
        public void write(ByteBufWriteContext context, Byte source, AdvancedByteBuf byteBuf) {
            byteBuf.writeByte(source);
        }

    }

    @Component
    public static class ShortHandler implements ByteBufReader<Short>, ByteBufWriter<Short> {

        @Override
        public Short read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readShort();
        }

        @Override
        public void write(ByteBufWriteContext context, Short source, AdvancedByteBuf byteBuf) {
            byteBuf.writeShort(source);
        }

    }

    @Component
    public static class IntegerHandler implements ByteBufReader<Integer>, ByteBufWriter<Integer> {

        @Override
        public Integer read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readInt();
        }

        @Override
        public void write(ByteBufWriteContext context, Integer source, AdvancedByteBuf byteBuf) {
            byteBuf.writeInt(source);
        }

    }

    @Component
    public static class LongHandler implements ByteBufReader<Long>, ByteBufWriter<Long> {

        @Override
        public Long read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readLong();
        }

        @Override
        public void write(ByteBufWriteContext context, Long source, AdvancedByteBuf byteBuf) {
            byteBuf.writeLong(source);
        }

    }

    @Component
    public static class FloatHandler implements ByteBufReader<Float>, ByteBufWriter<Float> {

        @Override
        public Float read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readFloat();
        }

        @Override
        public void write(ByteBufWriteContext context, Float source, AdvancedByteBuf byteBuf) {
            byteBuf.writeFloat(source);
        }

    }

    @Component
    public static class DoubleHandler implements ByteBufReader<Double>, ByteBufWriter<Double> {

        @Override
        public Double read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readDouble();
        }

        @Override
        public void write(ByteBufWriteContext context, Double source, AdvancedByteBuf byteBuf) {
            byteBuf.writeDouble(source);
        }

    }

    @Component
    public static class BooleanHandler implements ByteBufReader<Boolean>, ByteBufWriter<Boolean> {

        @Override
        public Boolean read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readBoolean();
        }

        @Override
        public void write(ByteBufWriteContext context, Boolean source, AdvancedByteBuf byteBuf) {
            byteBuf.writeBoolean(source);
        }

    }

    @Component
    public static class CharHandler implements ByteBufReader<Character>, ByteBufWriter<Character> {

        @Override
        public Character read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readChar();
        }

        @Override
        public void write(ByteBufWriteContext context, Character source, AdvancedByteBuf byteBuf) {
            byteBuf.writeChar(source);
        }

    }

    @Component
    public static class StringHandler implements ByteBufReader<String>, ByteBufWriter<String> {

        @Override
        public String read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readString();
        }

        @Override
        public void write(ByteBufWriteContext context, String source, AdvancedByteBuf byteBuf) {
            byteBuf.writeString(source);
        }

    }

    @Component
    public static class UUIDHandler implements ByteBufReader<UUID>, ByteBufWriter<UUID> {

        @Override
        public UUID read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readUUID();
        }

        @Override
        public void write(ByteBufWriteContext context, UUID source, AdvancedByteBuf byteBuf) {
            byteBuf.writeUUID(source);
        }

    }

    @Component
    public static class ItemHandler implements ByteBufReader<ItemStack>, ByteBufWriter<ItemStack> {

        @Override
        public ItemStack read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readItem();
        }

        @Override
        public void write(ByteBufWriteContext context, ItemStack source, AdvancedByteBuf byteBuf) {
            byteBuf.writeItem(source);
        }

    }

    @Component
    public static class VectorHandler implements ByteBufReader<Vector>, ByteBufWriter<Vector> {

        @Override
        public Vector read(ByteBufReadContext context, AdvancedByteBuf source) {
            return new Vector(source.readDouble(), source.readDouble(), source.readDouble());
        }

        @Override
        public void write(ByteBufWriteContext context, Vector source, AdvancedByteBuf byteBuf) {
            byteBuf.writeDouble(source.getX());
            byteBuf.writeDouble(source.getY());
            byteBuf.writeDouble(source.getZ());
        }

    }

    @Component
    public static class MapWriter implements ByteBufWriter<Map<?, ?>> {

        @Override
        public void write(ByteBufWriteContext context, Map<?, ?> source, AdvancedByteBuf byteBuf) {
            byteBuf.writeMap(source);
        }

    }

    @Component
    public static class EnumWriter implements ByteBufWriter<Enum<?>> {

        @Override
        public void write(ByteBufWriteContext context, Enum<?> source, AdvancedByteBuf byteBuf) {
            byteBuf.writeString(source.name());
        }

    }

    @Component
    public static class ColorHandler implements ByteBufReader<Color>, ByteBufWriter<Color> {

        @Override
        public Color read(ByteBufReadContext context, AdvancedByteBuf source) {
            return source.readColor();
        }

        @Override
        public void write(ByteBufWriteContext context, Color source, AdvancedByteBuf byteBuf) {
            byteBuf.writeColor(source);
        }

    }


}
