package dev.matswuuu.sprukkit.game.whitelist;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import ru.cristalix.core.permissions.IGroup;

import java.io.File;
import java.io.FileReader;
import java.nio.file.Paths;
import java.util.Set;

@DependsOn("stringToGroupConverter")
@ConfigurationProperties("sprukkit.whitelist")
@Configuration
@Slf4j
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WhitelistConfiguration {

    private static final String FILE_NAME = "sprukkit-whitelist.json";

    boolean applyHigherGroups;
    Set<IGroup> whitelistedGroups = Set.of();
    Set<IGroup> blacklistedGroups = Set.of();
    Set<IGroup> suppressTestWarningGroups = Set.of();
    String testWarning = "sprukkit.whitelist.test-warning";
    String blacklistedMessage = "You are blacklisted or not allowed to join this server!";

    @Bean
    @SuppressWarnings("ResultOfMethodCallIgnored")
    @SneakyThrows
    public File whiteListFile() {
        var file = Paths.get(System.getProperty("user.dir")).resolve(FILE_NAME).toFile();
        if (!file.exists()) file.createNewFile();
        return file;
    }

    @Bean
    public JsonObject whitelistJson(File whiteListFile) {
        try {
            var jsonObject = new Gson().fromJson(new FileReader(whiteListFile), JsonObject.class);
            return jsonObject == null ? new JsonObject() : jsonObject;
        } catch (Exception ignore) {
            log.warn("Couldn't read {}, return an empty list", FILE_NAME);
            return new JsonObject();
        }
    }

}
