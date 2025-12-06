package dev.matswuuu.scp.map.listener;

import dev.matswuuu.scp.map.RootSCPMapService;
import dev.matswuuu.scp.plugin.map.Schematic;
import dev.matswuuu.scp.plugin.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.plugin.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.util.UtilWorld;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LoadGameMapSocketListener implements SocketListener<RequestLoadGameMapPackage> {

    RootSCPMapService mapService;
    ISocketClient socketClient;

    @Override
    public boolean isNotification() {
        return true;
    }

    @SneakyThrows
    private void moveWorld(UUID arenaId, String worldPath,
                           String sourceWorld, Vector offset) {
        var targetWorldName = arenaId.toString();
        var sourceDir = new File(Bukkit.getWorldContainer(), sourceWorld);
        var targetDir = new File(worldPath, targetWorldName);
        FileUtils.deleteDirectory(targetDir);
        FileUtils.moveDirectory(sourceDir, targetDir);
        Files.deleteIfExists(targetDir.toPath().resolve("session.lock"));

        log.info("Moved world from '{}' to '{}'", sourceDir.getAbsolutePath(), targetDir.getAbsolutePath());
        socketClient.write(new LoadGameMapPackage(arenaId, targetWorldName, offset));
    }

    @BukkitSync
    @Override
    public void onReceived(RealmId realmId, RequestLoadGameMapPackage packet) {
        var jsonMap = packet.getGameMap();
        var gameMap = mapService.fromJson(jsonMap);
        log.info("Creating world for map {}", jsonMap);

        var offset = packet.getOffset();
        var worldName = String.valueOf(jsonMap.hashCode());
        var world = UtilWorld.createWorld(null, worldName, false, false);
        var taregetLocation = WorldUtil.getLocation(world, offset);

        mapService.loadMap(gameMap, taregetLocation)
                .exceptionally(e -> {
                    log.error("Failed to load map {}", jsonMap, e);
                    return null;
                })
                .join();
        world.save();
        Bukkit.unloadWorld(world, true);

        // TODO: Move to subdir (arena)
        moveWorld(packet.getArenaId(), packet.getWorldPath(), worldName, offset);
    }

}
