package dev.matswuuu.sprukkit.wada.multichat;

import dev.matswuuu.sprukkit.wada.multichat.configuration.ChatProperties;
import dev.matswuuu.sprukkit.wada.multichat.configuration.MultiChatConfiguration;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.multichat.data.ChatData;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@ConditionalOnProperty("sprukkit.wada.multi-chat.enabled")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MultiChatInitializer {

    MultiChatConfiguration chatConfiguration;
    Wada wada;

    @PostConstruct
    public void init() {
        var multiChatManager = wada.getMultiChatManager();
        multiChatManager.setAutoSendChatOnJoin(chatConfiguration.isAutoSendChatOnJoin());

        var global = chatConfiguration.getGlobal().stream()
                .map(ChatProperties::toChatData)
                .toArray(ChatData[]::new);
        multiChatManager.createChats(global);
    }

}
