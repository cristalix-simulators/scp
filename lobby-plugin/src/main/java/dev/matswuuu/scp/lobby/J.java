package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.twindetector.ClientHardwareService;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.LoginListener;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.GroupType;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.IPermissionService;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class J {

    ClientHardwareService clientHardwareService;

    public void update() {
        var playersIds = Bukkit.getOnlinePlayers().stream()
                .map(v -> v.getPlayer().getUniqueId())
                .toArray(UUID[]::new);
        if (playersIds.length < 2) return;

        var options = ClientHardwareService.ComparingOptions.builder()
                .cpu(true)
                .gpu(true)
                .platform(true)
                .hardwareAddress(true)
                .build();
        System.out.println("Twink probability: " + clientHardwareService.getTwinkMatch(options, playersIds) * 100 + "%");;
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPostJoinEvent event) {
        var player = event.getPlayer();
        if (player.getName().toLowerCase().contains("matswuuu")) {
            NBTUtils.setString(player, "bedrockModel2", "bedrock/miyabi.model");
            player.updateProfile();
        }

        player.sendMessage(ChatColor.RED + "Привет! На данный момент SCP находится на стадии переписывания и обновления");
        player.sendMessage(ChatColor.YELLOW + "Следить на новостями можно в " + ChatColor.GREEN + "https://discord.gg/pMTgX5Sjur");
        player.sendMessage(ChatColor.YELLOW + "А также в " + ChatColor.GREEN + "https://t.me/cristalixscp");
    }

    @GenericEventHandler
    public void o(AsyncPlayerChatEvent event) {
        if (event.getMessage().equals("upd") && event.getPlayer().getName().equals("matswuuu")) {
            update();
            event.setCancelled(true);
        }
    }

}
