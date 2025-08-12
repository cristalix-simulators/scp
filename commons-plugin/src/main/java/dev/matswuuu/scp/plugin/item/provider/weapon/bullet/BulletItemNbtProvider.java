package dev.matswuuu.scp.plugin.item.provider.weapon.bullet;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.weapon.bullet.BulletDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class BulletItemNbtProvider extends ItemNbtProvider<BulletDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof BulletDefinition;
    }

    @Override
    public List<String> getLore(BulletDefinition itemDefinition) {
        return List.of();
    }

    @Override
    public Map<String, NBTBase> getNbt(BulletDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.BULLET_TYPE));
        return nbtMap;
    }

}
