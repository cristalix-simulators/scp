package dev.matswuuu.scp.game.chat.configuration;

import dev.matswuuu.scp.plugin.chat.ChatType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties("scp.chat")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ChatProperties {

    Map<ChatType, Integer> maxDistance;

}
