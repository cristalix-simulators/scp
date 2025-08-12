package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum SCP914State {
    WORKING(SCPi18n.SCP_GAME_MAP_SCP914_WORKING),
    PREPARING(SCPi18n.SCP_GAME_MAP_SCP914_PREPARING),
    WAITING(SCPi18n.SCP_GAME_MAP_SCP914_START);

    String text;
}
