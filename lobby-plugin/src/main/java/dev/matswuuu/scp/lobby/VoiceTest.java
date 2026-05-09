package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import ru.cristalix.core.voice.IVoiceService;

@Component
public class VoiceTest {

    private final AbstractSpringPlugin plugin;

    public VoiceTest(AbstractSpringPlugin plugin) {
        this.plugin = plugin;
    }

    @PostConstruct
    public void init() {
        IVoiceService.register(plugin);

        IVoiceService voiceService = IVoiceService.get();
        voiceService.initWorldVoiceController();
    }

}
