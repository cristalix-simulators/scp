package dev.matswuuu.sprukkit.wada.multichat.configuration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties("sprukkit.wada.multi-chat")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MultiChatConfiguration {

    boolean autoSendChatOnJoin = true;
    List<ChatProperties> global = List.of();

}
