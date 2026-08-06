package dev.matswuuu.scp.chat.config;

import dev.matswuuu.scp.chat.ChatType;
import lombok.Data;

import java.util.Map;

@Data
public class ChatConfig {

    Map<ChatType, Integer> maxDistance;

}
