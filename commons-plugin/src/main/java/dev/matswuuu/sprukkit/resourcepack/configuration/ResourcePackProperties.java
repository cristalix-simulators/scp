package dev.matswuuu.sprukkit.resourcepack.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.IOException;
import java.net.URI;

@ConfigurationProperties("sprukkit.resource-pack")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ResourcePackProperties {

    boolean autoDownload = true;
    String url;
    String hash;

    public void setUrl(String url) {
        this.url = url;

        try (var stream = URI.create(url).toURL().openStream()) {
            hash = DigestUtils.sha1Hex(stream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to get resource pack hash", e);
        }
    }

}
