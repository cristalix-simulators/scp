package dev.matswuuu.scp.season;

import lombok.Data;
import ru.cristalix.core.statistic.StatisticPeriod;

@Data
public class SeasonConfig {

    private StatisticPeriod period = StatisticPeriod.QUARTER;
    private String displayNameFormat = "Сезон %s";

}
