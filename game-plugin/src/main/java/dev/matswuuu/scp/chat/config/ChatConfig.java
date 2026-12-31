package dev.matswuuu.scp.chat.config;

import dev.matswuuu.scp.chat.ChatType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.Map;

@Data
public class ChatConfig {

    @NotEmpty
    private Map<@NotNull ChatType, Integer> maxDistance;
    @Positive
    private int maxVoiceDistance;

}
