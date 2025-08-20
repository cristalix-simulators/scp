package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.LoginListener;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.GroupType;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.IPermissionService;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class J {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPostJoinEvent event) {
        var player = event.getPlayer();
        if (player.getName().toLowerCase().contains("matswuuu")) {
            NBTUtils.setString(player, "bedrockModel2", "bedrock/miyabi.model");
            player.updateProfile();
        }

        player.sendMessage(ChatColor.RED + "Привет! На данный момент SCP находится на стадии переписывания и обновления");
        player.sendMessage(ChatColor.RED + "На этом сервере переодически будут выходить переписанные или бета механики");
        player.sendMessage(ChatColor.YELLOW + "Следить на новостями можно в " + ChatColor.GREEN + "https://discord.gg/pMTgX5Sjur");
        player.sendMessage(ChatColor.YELLOW + "А также в " + ChatColor.GREEN + "https://t.me/cristalixscp");
    }

}
