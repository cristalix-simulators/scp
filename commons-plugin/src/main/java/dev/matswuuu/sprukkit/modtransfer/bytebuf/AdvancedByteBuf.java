package dev.matswuuu.sprukkit.modtransfer.bytebuf;

import dev.xdark.feder.NetUtil;
import gg.cristalix.wada.color.Color;
import io.netty.buffer.AbstractByteBuf;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import org.apache.commons.lang3.ClassUtils;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import ru.cristalix.core.math.V3;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Улучшенный {@link AbstractByteBuf}
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdvancedByteBuf extends PacketDataSerializer {

    Map<Class<?>, Function<Object, ?>> writeFunctions = new HashMap<>() {{
        put(Byte.class, (object) -> writeByte((byte) object));
        put(Short.class, (object) -> writeShort((short) object));
        put(Integer.class, (object) -> writeInt((int) object));
        put(Long.class, (object) -> writeLong((long) object));
        put(Double.class, (object) -> writeDouble((double) object));
        put(Float.class, (object) -> writeFloat((float) object));
        put(Boolean.class, (object) -> writeBoolean((boolean) object));
        put(Character.class, (object) -> writeChar((char) object));
        put(String.class, (object) -> writeString((String) object));
        put(UUID.class, (object) -> writeUUID((UUID) object));
        put(ItemStack.class, (object) -> writeItem((ItemStack) object));
    }};
    Map<Class<?>, Supplier<?>> readSuppliers = new HashMap<>() {{
        put(Byte.class, () -> readByte());
        put(Short.class, () -> readShort());
        put(Integer.class, () -> readInt());
        put(Long.class, () -> readLong());
        put(Double.class, () -> readDouble());
        put(Float.class, () -> readFloat());
        put(Boolean.class, () -> readBoolean());
        put(Character.class, () -> readChar());
        put(String.class, () -> readString());
        put(UUID.class, () -> readUUID());
        put(ItemStack.class, () -> readItem());
    }};

    public AdvancedByteBuf(ByteBuf byteBuf) {
        super(byteBuf);
    }

    public AdvancedByteBuf() {
        this(Unpooled.buffer());
    }

    public AdvancedByteBuf(byte[] bytes) {
        this();
        writeBytes(bytes);
    }

    public byte[] readBytes() {
        var bytes = new byte[readableBytes()];
        getBytes(readerIndex(), bytes);
        return bytes;
    }

    public AdvancedByteBuf writeBytes(ByteBuf byteBuf) {
        super.writeBytes(byteBuf);
        return this;
    }

    public AdvancedByteBuf writeByte(byte i) {
        writeByte((int) i);
        return this;
    }

    public AdvancedByteBuf writeByte(int i) {
        super.writeByte(i);
        return this;
    }

    public AdvancedByteBuf writeShort(short i) {
        writeShort((int) i);
        return this;
    }

    public AdvancedByteBuf writeShort(int i) {
        super.writeShort(i);
        return this;
    }

    public AdvancedByteBuf writeInt(int i) {
        super.writeInt(i);
        return this;
    }

    public AdvancedByteBuf writeLong(long i) {
        super.writeLong(i);
        return this;
    }

    public AdvancedByteBuf writeFloat(float i) {
        super.writeFloat(i);
        return this;
    }

    public AdvancedByteBuf writeDouble(double i) {
        super.writeDouble(i);
        return this;
    }

    public AdvancedByteBuf writeBoolean(boolean i) {
        super.writeBoolean(i);
        return this;
    }

    public AdvancedByteBuf writeChar(char i) {
        writeChar((int) i);
        return this;
    }

    public AdvancedByteBuf writeChar(int i) {
        super.writeChar(i);
        return this;
    }

    public AdvancedByteBuf writeString(String s) {
        NetUtil.writeUtf8(s, this);
        return this;
    }

    public String readString() {
        return NetUtil.readUtf8(this);
    }

    public AdvancedByteBuf writeItem(ItemStack item) {
        a(CraftItemStack.asNMSCopy(item));
        return this;
    }

    public ItemStack readItem() {
        return k().asBukkitCopy();
    }

    public AdvancedByteBuf writeUUID(UUID uuid) {
        writeLong(uuid.getMostSignificantBits());
        writeLong(uuid.getLeastSignificantBits());
        return this;
    }

    public UUID readUUID() {
        return new UUID(readLong(), readLong());
    }

    public AdvancedByteBuf writeColor(Color color) {
        writeInt(color.getIntR());
        writeInt(color.getIntG());
        writeInt(color.getIntB());
        writeInt(color.getIntAlpha());
        return this;
    }

    public Color readColor() {
        var r = readInt();
        var g = readInt();
        var b = readInt();
        var a = readInt();
        return new Color(r, g, b, a);
    }

    public <T> AdvancedByteBuf writeCollection(Collection<T> collection, Consumer<T> writer) {
        writeInt(collection.size());
        for (val o : collection)
            writer.accept(o);

        return this;
    }

    public  <T, R extends Collection<T>> R readCollection(R collection, Supplier<T> reader) {
        val size = readInt();
        for (int i = 0; i < size; i++)
            collection.add(reader.get());

        return collection;
    }

    public AdvancedByteBuf writeByteCollection(Collection<Byte> collection) {
        return writeCollection(collection, this::writeByte);
    }

    public List<Byte> readByteList() {
        return readCollection(new ArrayList<>(), this::readByte);
    }

    public Set<Byte> readByteSet() {
        return readCollection(new HashSet<>(), this::readByte);
    }

    public <R extends Collection<Byte>> R readByteCollection(R collection) {
        return readCollection(collection, this::readByte);
    }

    public AdvancedByteBuf writeShortCollection(Collection<Short> collection) {
        return writeCollection(collection, this::writeShort);
    }

    public List<Short> readShortList() {
        return readCollection(new ArrayList<>(), this::readShort);
    }

    public Set<Short> readShortSet() {
        return readCollection(new HashSet<>(), this::readShort);
    }

    public <R extends Collection<Short>> R readShortCollection(R collection) {
        return readCollection(collection, this::readShort);
    }

    public AdvancedByteBuf writeIntCollection(Collection<Integer> collection) {
        return writeCollection(collection, this::writeInt);
    }

    public List<Integer> readIntList() {
        return readCollection(new ArrayList<>(), this::readInt);
    }

    public Set<Integer> readIntSet() {
        return readCollection(new HashSet<>(), this::readInt);
    }

    public <R extends Collection<Integer>> R readIntCollection(R collection) {
        return readCollection(collection, this::readInt);
    }

    public AdvancedByteBuf writeLongCollection(Collection<Long> collection) {
        return writeCollection(collection, this::writeLong);
    }

    public List<Long> readLongList() {
        return readCollection(new ArrayList<>(), this::readLong);
    }

    public Set<Long> readLongSet() {
        return readCollection(new HashSet<>(), this::readLong);
    }

    public <R extends Collection<Long>> R readLongCollection(R collection) {
        return readCollection(collection, this::readLong);
    }

    public AdvancedByteBuf writeDoubleCollection(Collection<Double> collection) {
        return writeCollection(collection, this::writeDouble);
    }

    public List<Double> readDoubleList() {
        return readCollection(new ArrayList<>(), this::readDouble);
    }

    public Set<Double> readDoubleSet() {
        return readCollection(new HashSet<>(), this::readDouble);
    }

    public <R extends Collection<Double>> R readDoubleCollection(R collection) {
        return readCollection(collection, this::readDouble);
    }

    public AdvancedByteBuf writeFloatCollection(Collection<Float> collection) {
        return writeCollection(collection, this::writeFloat);
    }

    public List<Float> readFloatList() {
        return readCollection(new ArrayList<>(), this::readFloat);
    }

    public Set<Float> readFloatSet() {
        return readCollection(new HashSet<>(), this::readFloat);
    }

    public <R extends Collection<Float>> R readFloatCollection(R collection) {
        return readCollection(collection, this::readFloat);
    }

    public AdvancedByteBuf writeBooleanCollection(Collection<Boolean> collection) {
        return writeCollection(collection, this::writeBoolean);
    }

    public List<Boolean> readBooleanList() {
        return readCollection(new ArrayList<>(), this::readBoolean);
    }

    public Set<Boolean> readBooleanSet() {
        return readCollection(new HashSet<>(), this::readBoolean);
    }

    public <R extends Collection<Boolean>> R readBooleanCollection(R collection) {
        return readCollection(collection, this::readBoolean);
    }

    public AdvancedByteBuf writeCharCollection(Collection<Character> collection) {
        return writeCollection(collection, this::writeChar);
    }

    public List<Character> readCharList() {
        return readCollection(new ArrayList<>(), this::readChar);
    }

    public Set<Character> readCharSet() {
        return readCollection(new HashSet<>(), this::readChar);
    }

    public <R extends Collection<Character>> R readCharCollection(R collection) {
        return readCollection(collection, this::readChar);
    }

    public AdvancedByteBuf writeStringCollection(Collection<String> collection) {
        return writeCollection(collection, this::writeString);
    }

    public List<String> readStringList() {
        return readCollection(new ArrayList<>(), this::readString);
    }

    public Set<String> readStringSet() {
        return readCollection(new HashSet<>(), this::readString);
    }

    public <R extends Collection<String>> R readStringCollection(R collection) {
        return readCollection(collection, this::readString);
    }

    public AdvancedByteBuf writeUUIDCollection(Collection<UUID> collection) {
        return writeCollection(collection, this::writeUUID);
    }

    public List<UUID> readUUIDList() {
        return readCollection(new ArrayList<>(), this::readUUID);
    }

    public Set<UUID> readUUIDSet() {
        return readCollection(new HashSet<>(), this::readUUID);
    }

    public <R extends Collection<UUID>> R readUUIDCollection(R collection) {
        return readCollection(collection, this::readUUID);
    }

    public AdvancedByteBuf writeItemCollection(Collection<ItemStack> collection) {
        return writeCollection(collection, this::writeItem);
    }

    public List<ItemStack> readItemList() {
        return readCollection(new ArrayList<>(), this::readItem);
    }

    public Set<ItemStack> readItemSet() {
        return readCollection(new HashSet<>(), this::readItem);
    }

    public <R extends Collection<ItemStack>> R readItemCollection(R collection) {
        return readCollection(collection, this::readItem);
    }

    public AdvancedByteBuf writeMap(Map<?, ?> map) {
        writeInt(map.size());
        for (val e : map.entrySet())
            write(e.getKey()).write(e.getValue());

        return this;
    }

    public AdvancedByteBuf write(Object object) {
        writeFunctions.get(ClassUtils.primitiveToWrapper(object.getClass())).apply(object);
        return this;
    }

    @SuppressWarnings("unchecked")
    public <K, V> Map<K, V> readMap(Class<K> keyClass, Class<V> valueClass) {
        val keyType = ClassUtils.primitiveToWrapper(keyClass);
        val valueType = ClassUtils.primitiveToWrapper(valueClass);
        val size = readInt();

        val map = new HashMap<K, V>();
        for (int i = 0; i < size; i++) {
            val key = (K) readSuppliers.get(keyType).get();
            val value = (V) readSuppliers.get(valueType).get();
            map.put(key, value);
        }

        return map;
    }

    public AdvancedByteBuf writeV3(V3 v3) {
        writeDouble(v3.getX());
        writeDouble(v3.getY());
        writeDouble(v3.getZ());
        return this;
    }

    public AdvancedByteBuf writeVector(Vector vector) {
        writeDouble(vector.getX());
        writeDouble(vector.getY());
        writeDouble(vector.getZ());
        return this;
    }

    public V3 readV3() {
        return new V3(readDouble(), readDouble(), readDouble());
    }

}
