package dev.matswuuu.scp.player;

import dev.matswuuu.scp.util.i18n.I18nPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

public enum StatisticsKey {
    TOTAL_GAMES,
    TOTAL_WINS,
    TOTAL_LOSES,
    TOTAL_KILLS,
    TOTAL_DEATHS,

    SEASON_GAMES,
    SEASON_WINS,
    SEASON_LOSES,
    SEASON_KILLS,
    SEASON_DEATHS,

    // Game
    KILLS,
    DEATHS,
    DEALT_DAMAGE,
    RECEIVED_DAMAGE,
    PLAYTIME,

    // Lobby
    LOBBY_PLAYTIME;

    public String getLocalizedName() {
        return I18nPattern.STATISTICS_NAME.formatted(name());
    }

}
