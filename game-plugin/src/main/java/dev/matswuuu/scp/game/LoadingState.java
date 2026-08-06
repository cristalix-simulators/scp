package dev.matswuuu.scp.game;

import dev.matswuuu.scp.SCPi18n;
import lombok.Getter;

@Getter
public enum LoadingState {
    LOADING_MAP(SCPi18n.SCP_GAME_LOADING_STATE_MAP);

    private final String localizedText;

    LoadingState(String localizedText) {
        this.localizedText = localizedText;
    }
}
