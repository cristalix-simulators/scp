package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.util.i18n.I18nPattern;

public enum StatisticsKey {
    KILLS,
    DEATHS,
    DEALT_DAMAGE,
    RECEIVED_DAMAGE,
    PLAYTIME;

    public String getLocalizedName() {
        return I18nPattern.STATISTICS_NAME.formatted(name());
    }

}
