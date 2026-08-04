package dev.matswuuu.sprukkit.mod;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.UtilNetty;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.jar.JarFile;

/**
 * Загрузчик модов
 */
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@SuppressWarnings("all")
public class ModLoader  {

    SchedulerService schedulerService;
    Map<String, ByteBuf> mods = new HashMap<>();
    @Getter
    String modsPath = "./mods/";

    @SneakyThrows
    private Properties getModProperties(InputStream inputStream) {
        return new Properties(){{
            load(inputStream);
        }};
    }

    @SneakyThrows
    private Properties getModProperties(File file) {
        var jarFile = new JarFile(file);
        var stream = jarFile.getInputStream(jarFile.getEntry("mod.properties"));
        return getModProperties(stream);
    }

    @SneakyThrows
    @PostConstruct
    public void init() {
        var modsFile = new File(modsPath);
        if (!modsFile.exists()) modsFile.mkdir();

        for (var file : modsFile.listFiles()) {
            load(file);
            log.info("Mod {} loaded", file.getName());
        }

        schedulerService.runTaskAsynchronously(new ModReloadTask(this));
    }

    @SneakyThrows
    private void readModStream(ByteBuf buffer, InputStream stream) {
        var data = new byte[stream.available()];
        IOUtils.readFully(stream, data);

        var tmp = Unpooled.buffer(data.length + 4);
        UtilNetty.writeByteArray(tmp, data);
        buffer.writeBytes(ByteBufUtil.getBytes(tmp, 0, tmp.writerIndex(), false));
    }

    @SneakyThrows
    public void load(File file) {
        if (file == null) return;

        var inputStream = new FileInputStream(file);
        var buffer = Unpooled.buffer();
        readModStream(buffer, inputStream);

        mods.put(file.getName(), buffer);
    }

    public void send(String modName, Player player) {
        var buffer = mods.get(modName);
        if (buffer == null) return;

        PlayerUtil.getConnection(player).sendPacket(
                new PacketPlayOutCustomPayload("xdark:mod", new PacketDataSerializer(buffer.retainedSlice())));
    }

    public void reload(File file) {
        try {
            load(file);

            var properties = getModProperties(file);
            var modName = properties.getProperty("name");

            var main = properties.getProperty("main");
            ModTransferManager.get()
                    .sendAll("sdkreload", main)
                    .sendAll("sdk4reload", main);

            for (var player : Bukkit.getOnlinePlayers()) {
                send(file.getName(), player);
                I18n.sendTranslatableMessage(player, "sprukkit.mod.reloaded", modName);
            }

            log.info("Mod " + modName + " reloaded");
        } catch (Exception e) {
        }
    }

    public void remove(File file) {
        var properties = getModProperties(file);
        var namespace = properties.getProperty("namespace");

        ModTransferManager.get().sendAll("sprukkit:remove-mod", namespace);
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        for (var mod : mods.keySet())
            send(mod, player);
    }

}
