package dev.matswuuu.sprukkit.wada.menu.battlepass.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.util.MapCleaner;
import dev.matswuuu.sprukkit.wada.menu.battlepass.BattlePassMenuInitializer;
import dev.matswuuu.sprukkit.wada.menu.battlepass.commad.BattlePassMenuCommand;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.battlepass.BattlePassDataProvider;
import dev.matswuuu.wada.menu.battlepass.BattlePassInfoProvider;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@ConfigurationProperties("sprukkit.wada.menu.battle-pass")
@ConditionalOnBean(WadaAddons.class)
@Configuration
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMenuConfiguration {

    Map<String, Object> settings;

    public void setSettings(Map<String, Object> settings) {
        this.settings = MapCleaner.convert(settings);
    }

    @ConditionalOnProperty(prefix = "sprukkit.wada.menu.battle-pass", name = "enabled")
    @ConditionalOnMissingBean
    @Bean
    public BattlePassSettings battlePassSettings(ObjectMapper objectMapper) {
        return objectMapper.convertValue(settings, BattlePassSettings.class);
    }

    @ConditionalOnBean(BattlePassSettings.class)
    @Bean
    public BattlePassMenuCommand battlePassMenuCommand(WadaAddons wadaAddons) {
        return new BattlePassMenuCommand(wadaAddons);
    }

    @ConditionalOnBean({
            BattlePassSettings.class,
            BattlePassDataProvider.class,
            BattlePassInfoProvider.class
    })
    @Bean
    public BattlePassMenuInitializer battlePassMenuInitializer(WadaAddons wadaAddons,
                                                               BattlePassSettings battlePassSettings,
                                                               BattlePassDataProvider dataProvider,
                                                               BattlePassInfoProvider infoProvider) {
        return new BattlePassMenuInitializer(wadaAddons, battlePassSettings, dataProvider, infoProvider);
    }

}
