package dev.matswuuu.scp.game.item.camouflage;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.camouflage.CamouflageManager;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CamouflageManagerImpl implements CamouflageManager {

    RoleService roleService;
    CooldownService cooldownService;

    @Override
    public void open(SCPPlayer player, ItemStack itemStack) {
        var roles = NBTUtils.getNbtTag(itemStack).getList(ItemNBT.CAMOUFLAGE_ROLES, 8).list.stream()
                .map(v -> ((NBTTagString) v).data)
                .map(roleService::getRole)
                .toList();
    }

    @Override
    public void enable(SCPPlayer scpPlayer, String role) {
        var player = scpPlayer.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        var cooldown = NBTUtils.getLong(itemStack, ItemNBT.COOLDOWN);

        cooldownService.cacheExecute(scpPlayer, "camouflage", () -> {

        }, cooldown, TimeUnit.MILLISECONDS);
    }

    @Override
    public void diable(SCPPlayer scpPlayer) {

    }

}
