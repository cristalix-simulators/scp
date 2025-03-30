package dev.matswuuu.scp.lobby.plugin.item.provider.weapon;

import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.GunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.item.Gun;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;
import ru.cristalix.core.nbt.v1_12_R1.NbtString;


import java.util.Map;

@Component
public class GunNbtProvider implements ItemNbtProvider<Gun, GunDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof GunDefinition;
    }

    @Override
    public Map<String, NBTBase> getNbt(GunDefinition itemDefinition) {
        return Map.of(
//                VItem.ID, NbtString.nbt(item.getId()),
                VItem.NAME, new NBTTagString(itemDefinition.getName()),
                VItem.TYPE, new NBTTagString(Gun.TYPE),
                Gun.BULLETS_CAPACITY, new NBTTagInt(itemDefinition.getBulletsCapacity()),
                Gun.RECHARGE_DURATION, new NBTTagLong(itemDefinition.getRechargeDuration().toMillis()),
                Gun.SHOOT_COOLDOWN, new NBTTagLong(itemDefinition.getShootCooldown().toMillis())
//                Gun.BULLETS, NbtInt.nbt(item.getBullets())
        );
    }

}
