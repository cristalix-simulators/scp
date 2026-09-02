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
        this.url = url.replace("rustorage", "storage");
    }

}
