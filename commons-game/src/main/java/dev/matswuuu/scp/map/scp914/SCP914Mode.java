package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum SCP914Mode {
    DOWNGRADE(SCPi18n.SCP_GAME_MAP_SCP914_DOWNGRADE_INDICATOR),
    UPGRADE(SCPi18n.SCP_GAME_MAP_SCP914_UPGRADE_INDICATOR);

    String indicatorText;
}
