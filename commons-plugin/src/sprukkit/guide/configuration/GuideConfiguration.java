package dev.matswuuu.sprukkit.guide.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.guide.GuideServiceImpl;
import dev.matswuuu.guide.GuideSettings;
import dev.matswuuu.guide.zone.ZoneProvider;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.guide.SprukkitZoneProvider;
import dev.matswuuu.sprukkit.guide.command.GuideCommand;
import dev.matswuuu.sprukkit.guide.command.GuideSkipCommand;
import dev.matswuuu.sprukkit.guide.command.GuideStartCommand;
import dev.matswuuu.sprukkit.util.MapCleaner;
import dev.matswuuu.wada.WadaAddons;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.Collections;
import java.util.Map;

@ConditionalOnProperty(name = "sprukkit.guide.enable", havingValue = "true")
@ConfigurationProperties("sprukkit.guide")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideConfiguration {

    Map<String, Object> settings = Collections.emptyMap();

    public void setSettings(Map<String, Object> settings) {
        this.settings = MapCleaner.convert(settings);
    }

    @Bean
    public GuideSettings guideSettings(ObjectMapper objectMapper) {
        return objectMapper.convertValue(settings, GuideSettings.class);
    }

    @DependsOn("npcInitializer")
    @Bean
    public GuideService guideService(GuideSettings settings,
                                     Wada wada,
                                     WadaAddons wadaAddons,
                                     ZoneProvider zoneProvider) {
        var service = new GuideServiceImpl(settings, wada, wadaAddons);
        service.setZoneProvider(zoneProvider);
        return service;
    }

    @ConditionalOnMissingBean(ZoneProvider.class)
    @Bean
    public ZoneProvider zoneProvider(GameWorldService gameWorldService) {
        return new SprukkitZoneProvider(gameWorldService);
    }

    // Commands
    @Bean
    public GuideCommand guideCommand(GuideStartCommand guideStartCommand,
                                     GuideSkipCommand guideSkipCommand) {
        return new GuideCommand(guideStartCommand, guideSkipCommand);
    }

    @Bean
    public GuideStartCommand guideStartCommand(GuideService guideService) {
        return new GuideStartCommand(guideService);
    }

    @Bean
    public GuideSkipCommand guideSkipCommand(GuideService guideService) {
        return new GuideSkipCommand(guideService);
    }

}
