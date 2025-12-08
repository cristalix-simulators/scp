package dev.matswuuu.scp.plugin.chat;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum ChatType {
    HUMAN(SCPi18n.SCP_CHAT_HUMAN_DISPLAY_NAME, SCPi18n.SCP_CHAT_HUMAN_TAG),
    SCP(SCPi18n.SCP_CHAT_SCP_DISPLAY_NAME, SCPi18n.SCP_CHAT_SCP_TAG);

    String displayName;
    String tag;
}
