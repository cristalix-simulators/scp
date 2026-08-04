package dev.matswuuu.sprukkit.wada.multichat.configuration;

import gg.cristalix.wada.component.multichat.data.ChatData;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatProperties {

    UUID chatId = UUID.randomUUID();
    @NotBlank
    String tag;
    @NotBlank
    String displayName;
    @NotBlank
    String shortName;
    int priority;

    public ChatData toChatData() {
        return ChatData.builder()
                .chatId(chatId)
                .tag(tag)
                .displayName(displayName)
                .shortName(shortName)
                .priority(priority)
                .build();
    }

}
