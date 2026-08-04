package dev.matswuuu.sprukkit.util;

import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@UtilityClass
public class NBTUtils {

    public NBTTagCompound getNbtTag(ItemStack itemStack) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        return nmsItem.getOrCreateTag();
    }

    public NBTTagCompound getNbtTag(Entity entity) {
        var nmsEntity = ((CraftEntity) entity).getHandle();
        return nmsEntity.getCustomNBT();
    }

    public ItemStack setNbtTag(ItemStack itemStack, NBTTagCompound tag) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        nmsItem.setTag(tag);
        itemStack.setItemMeta(CraftItemStack.getItemMeta(nmsItem));
        return CraftItemStack.asBukkitCopy(nmsItem);
    }

    public void setNbtTag(Entity entity, NBTTagCompound tag) {
        var nmsEntity = ((CraftEntity) entity).getHandle();
        nmsEntity.datawatcher.set(net.minecraft.server.v1_12_R1.Entity.CUSTOM_NBT, tag);
        nmsEntity.datawatcher.markDirty(net.minecraft.server.v1_12_R1.Entity.CUSTOM_NBT);
    }

    public boolean hasKey(ItemStack itemStack, String key) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) || nbt.hasUUID(key);
    }

    public boolean hasKey(Entity entity, String key) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) || nbt.hasUUID(key);
    }

    private void removeUUID(NBTTagCompound nbt, String key) {
        nbt.remove(key + "Most");
        nbt.remove(key + "Least");
    }

    public ItemStack removeKey(ItemStack itemStack, String key) {
        var nbt = getNbtTag(itemStack);
        nbt.remove(key);
        removeUUID(nbt, key);
        return setNbtTag(itemStack, nbt);
    }

    public void removeKey(Entity entity, String key) {
        var nbt = getNbtTag(entity);
        nbt.remove(key);
        removeUUID(nbt, key);
        setNbtTag(entity, nbt);
    }

    public byte getByte(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getByte(key);
    }

    public byte getByte(Entity entity, String key) {
        return getNbtTag(entity).getByte(key);
    }

    public byte getByte(ItemStack itemStack, String key, byte defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getByte(key) : defaultValue;
    }

    public byte getByte(Entity entity, String key, byte defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getByte(key) : defaultValue;
    }

    public ItemStack setByte(ItemStack itemStack, String key, byte value) {
        var nbt = getNbtTag(itemStack);
        nbt.setByte(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setByte(Entity entity, String key, byte value) {
        var nbt = getNbtTag(entity);
        nbt.setByte(key, value);
        setNbtTag(entity, nbt);
    }

    public short getShort(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getShort(key);
    }

    public short getShort(Entity entity, String key) {
        return getNbtTag(entity).getShort(key);
    }

    public short getShort(ItemStack itemStack, String key, short defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getShort(key) : defaultValue;
    }

    public short getShort(Entity entity, String key, short defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getShort(key) : defaultValue;
    }

    public ItemStack setShort(ItemStack itemStack, String key, short value) {
        var nbt = getNbtTag(itemStack);
        nbt.setShort(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setShort(Entity entity, String key, short value) {
        var nbt = getNbtTag(entity);
        nbt.setShort(key, value);
        setNbtTag(entity, nbt);
    }

    public int getInt(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getInt(key);
    }

    public int getInt(Entity entity, String key) {
        return getNbtTag(entity).getInt(key);
    }

    public int getInt(ItemStack itemStack, String key, int defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getInt(key) : defaultValue;
    }

    public int getInt(Entity entity, String key, int defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getInt(key) : defaultValue;
    }

    public ItemStack setInt(ItemStack itemStack, String key, int value) {
        var nbt = getNbtTag(itemStack);
        nbt.setInt(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setInt(Entity entity, String key, int value) {
        var nbt = getNbtTag(entity);
        nbt.setInt(key, value);
        setNbtTag(entity, nbt);
    }

    public long getLong(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getLong(key);
    }

    public long getLong(Entity entity, String key) {
        return getNbtTag(entity).getLong(key);
    }

    public long getLong(ItemStack itemStack, String key, long defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getLong(key) : defaultValue;
    }

    public long getLong(Entity entity, String key, long defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getLong(key) : defaultValue;
    }

    public ItemStack setLong(ItemStack itemStack, String key, long value) {
        var nbt = getNbtTag(itemStack);
        nbt.setLong(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setLong(Entity entity, String key, long value) {
        var nbt = getNbtTag(entity);
        nbt.setLong(key, value);
        setNbtTag(entity, nbt);
    }

    public boolean getBoolean(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getBoolean(key);
    }

    public boolean getBoolean(Entity entity, String key) {
        return getNbtTag(entity).getBoolean(key);
    }

    public boolean getBoolean(ItemStack itemStack, String key, boolean defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getBoolean(key) : defaultValue;
    }

    public boolean getBoolean(Entity entity, String key, boolean defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getBoolean(key) : defaultValue;
    }

    public ItemStack setBoolean(ItemStack itemStack, String key, boolean value) {
        var nbt = getNbtTag(itemStack);
        nbt.setBoolean(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setBoolean(Entity entity, String key, boolean value) {
        var nbt = getNbtTag(entity);
        nbt.setBoolean(key, value);
        setNbtTag(entity, nbt);
    }

    public float getFloat(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getFloat(key);
    }

    public float getFloat(Entity entity, String key) {
        return getNbtTag(entity).getFloat(key);
    }

    public float getFloat(ItemStack itemStack, String key, float defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getFloat(key) : defaultValue;
    }

    public float getFloat(Entity entity, String key, float defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getFloat(key) : defaultValue;
    }

    public ItemStack setFloat(ItemStack itemStack, String key, float value) {
        var nbt = getNbtTag(itemStack);
        nbt.setFloat(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setFloat(Entity entity, String key, float value) {
        var nbt = getNbtTag(entity);
        nbt.setFloat(key, value);
        setNbtTag(entity, nbt);
    }

    public double getDouble(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getDouble(key);
    }

    public double getDouble(Entity entity, String key) {
        return getNbtTag(entity).getDouble(key);
    }

    public double getDouble(ItemStack itemStack, String key, double defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getDouble(key) : defaultValue;
    }

    public double getDouble(Entity entity, String key, double defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getDouble(key) : defaultValue;
    }

    public ItemStack setDouble(ItemStack itemStack, String key, double value) {
        var nbt = getNbtTag(itemStack);
        nbt.setDouble(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setDouble(Entity entity, String key, double value) {
        var nbt = getNbtTag(entity);
        nbt.setDouble(key, value);
        setNbtTag(entity, nbt);
    }

    public String getString(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getString(key);
    }

    public String getString(Entity entity, String key) {
        return getNbtTag(entity).getString(key);
    }

    public String getString(ItemStack itemStack, String key, String defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getString(key) : defaultValue;
    }

    public String getString(Entity entity, String key, String defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getString(key) : defaultValue;
    }

    public ItemStack setString(ItemStack itemStack, String key, String value) {
        var nbt = getNbtTag(itemStack);
        nbt.setString(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setString(Entity entity, String key, String value) {
        var nbt = getNbtTag(entity);
        nbt.setString(key, value);
        setNbtTag(entity, nbt);
    }

    public UUID getUUID(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getUUID(key);
    }

    public UUID getUUID(Entity entity, String key) {
        return getNbtTag(entity).getUUID(key);
    }

    public UUID getUUID(ItemStack itemStack, String key, UUID defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getUUID(key) : defaultValue;
    }

    public UUID getUUID(Entity entity, String key, UUID defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getUUID(key) : defaultValue;
    }

    public ItemStack setUUID(ItemStack itemStack, String key, UUID value) {
        var nbt = getNbtTag(itemStack);
        nbt.setUUID(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setUUID(Entity entity, String key, UUID value) {
        var nbt = getNbtTag(entity);
        nbt.setUUID(key, value);
        setNbtTag(entity, nbt);
    }

    public byte[] getByteArray(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getByteArray(key);
    }

    public byte[] getByteArray(Entity entity, String key) {
        return getNbtTag(entity).getByteArray(key);
    }

    public byte[] getByteArray(ItemStack itemStack, String key, byte[] defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getByteArray(key) : defaultValue;
    }

    public byte[] getByteArray(Entity entity, String key, byte[] defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getByteArray(key) : defaultValue;
    }

    public ItemStack setByteArray(ItemStack itemStack, String key, byte[] value) {
        var nbt = getNbtTag(itemStack);
        nbt.setByteArray(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setByteArray(Entity entity, String key, byte[] value) {
        var nbt = getNbtTag(entity);
        nbt.setByteArray(key, value);
        setNbtTag(entity, nbt);
    }

    public int[] getIntArray(ItemStack itemStack, String key) {
        return getNbtTag(itemStack).getIntArray(key);
    }

    public int[] getIntArray(Entity entity, String key) {
        return getNbtTag(entity).getIntArray(key);
    }

    public int[] getIntArray(ItemStack itemStack, String key, int[] defaultValue) {
        var nbt = getNbtTag(itemStack);
        return nbt.hasKey(key) ? nbt.getIntArray(key) : defaultValue;
    }

    public int[] getIntArray(Entity entity, String key, int[] defaultValue) {
        var nbt = getNbtTag(entity);
        return nbt.hasKey(key) ? nbt.getIntArray(key) : defaultValue;
    }

    public ItemStack setIntArray(ItemStack itemStack, String key, int[] value) {
        var nbt = getNbtTag(itemStack);
        nbt.setIntArray(key, value);
        return setNbtTag(itemStack, nbt);
    }

    public void setIntArray(Entity entity, String key, int[] value) {
        var nbt = getNbtTag(entity);
        nbt.setIntArray(key, value);
        setNbtTag(entity, nbt);
    }

}
