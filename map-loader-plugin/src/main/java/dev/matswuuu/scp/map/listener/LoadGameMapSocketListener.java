package dev.matswuuu.scp.map.listener;

import dev.matswuuu.scp.map.RootSCPMapService;
import dev.matswuuu.scp.plugin.map.packet.LoadGameMapPackage;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import dev.matswuuu.sprukkit.commons.socket.SocketListenerRegistrar;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.spigotmc.AsyncCatcher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.util.UtilWorld;

import java.io.File;
import java.util.UUID;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LoadGameMapSocketListener implements SocketListener<LoadGameMapPackage> {

    RootSCPMapService mapService;

    @SneakyThrows
    @Override
    public void onReceived(RealmId realmId, LoadGameMapPackage packet) {
        AsyncCatcher.enabled = false;

        var mapPath = packet.getMapPath();
        var gameMap = mapService.getGameMap(mapPath);
        log.info("Creating world for map {}", mapPath);

        var worldName = "%s-%s".formatted(mapPath.hashCode(), gameMap.hashCode());
//        if (!WorldUtil.worldExists(worldName)) {
            var world = UtilWorld.createWorld(null, worldName);
            var nmsWorld = WorldUtil.getNMSWorld(world);
            nmsWorld.captureBlockStates = true;
            nmsWorld.captureTreeGeneration = false;

            var taregetLocation = WorldUtil.getLocation(world, packet.getPos());
            mapService.loadMap(gameMap, taregetLocation).join();
            Bukkit.unloadWorld(world, true);
//        }

        var sourceFile = new File(Bukkit.getWorldContainer(), worldName);
        var targetFile = new File(packet.getWorldPath(), worldName);
        System.out.println(sourceFile);
        System.out.println(targetFile);
//        FileUtils.copyFile(sourceFile, targetFile);

        System.out.println(System.currentTimeMillis());
        packet.setWorldName(worldName);
    }

}
