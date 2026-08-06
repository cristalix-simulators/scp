package dev.matswuuu.scp.resourcepack;

import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.net.URI;

@Data
public class ResourcePackConfig {

    private String url;
    private String hash;

    public void setUrl(String url) {
        this.url = url;

        if (StringUtils.isBlank(url)) return;
        try (var stream = URI.create(url).toURL().openStream()) {
            hash = DigestUtils.sha1Hex(stream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to get resource pack hash", e);
        }
    }

}
