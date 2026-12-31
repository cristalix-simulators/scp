package dev.matswuuu.scp.queue.banner;

import dev.matswuuu.scp.queue.banner.config.QueueBannerProperties;
import org.jetbrains.annotations.NotNull;

public interface QueueBannerService {

    String PLAYING = "$playing";
    String WAITING = "$waiting";

    void createBanner(@NotNull QueueBannerProperties bannerProperties);

}
