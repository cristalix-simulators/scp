package dev.matswuuu.sprukkit.game.whitelist;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * Класс, отвечающий за сохранение вайтлиста в файл
 */
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WhitelistSaveTask {

    AbstractSpringPlugin plugin;
    File whiteListFile;
    JsonObject whitelistJson;

    @PostConstruct
    public void init() {
        plugin.addOnDisableHandler(1_000, this::save);
    }

    @SneakyThrows
    @Async
    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void save() {
        var outputStream = new FileOutputStream(whiteListFile);
        IOUtils.write(whitelistJson.toString(), outputStream, StandardCharsets.UTF_8);
    }

}
