package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum LoadingState {
    LOADING_MAP(SCPi18n.SCP_GAME_LOADING_STATE_MAP);

    String localizedText;
}
