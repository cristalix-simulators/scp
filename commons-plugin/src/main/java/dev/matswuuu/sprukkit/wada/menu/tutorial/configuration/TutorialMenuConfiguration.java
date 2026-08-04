package dev.matswuuu.sprukkit.wada.menu.tutorial.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.util.MapCleaner;
import dev.matswuuu.sprukkit.wada.menu.tutorial.TutorialMenuInitializer;
import dev.matswuuu.sprukkit.wada.menu.tutorial.command.TutorialMenuCommand;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.TutorialPlayerDataProvider;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSectionData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Optional;

@ConfigurationProperties("sprukkit.wada.menu.tutorial")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TutorialMenuConfiguration {

    Map<String, Object> settings;
    boolean groupAll = true;

    public void setSettings(Map<String, Object> settings) {
        this.settings = MapCleaner.convert(settings);
    }

    @ConditionalOnProperty(prefix = "sprukkit.wada.menu.tutorial", name = "enabled")
    @ConditionalOnMissingBean(TutorialSettings.class)
    @Bean
    public TutorialSettings tutorialSettings(ObjectMapper objectMapper) {
        var tutorialSettings = objectMapper.convertValue(settings, TutorialSettings.class);
        if (groupAll) {
            var topics = tutorialSettings.getSections().stream()
                    .flatMap(section -> section.getTopics().stream())
                    .toList();
            var allSection = new TutorialSectionData()
                    .setSectionName("Все")
                    .setTopics(topics);
            tutorialSettings.getSections().addFirst(allSection);
        }

        return tutorialSettings;
    }

    @ConditionalOnBean(TutorialSettings.class)
    @Bean
    public TutorialMenuCommand tutorialMenuCommand(WadaAddons wadaAddons) {
        return new TutorialMenuCommand(wadaAddons);
    }

    @ConditionalOnBean(TutorialSettings.class)
    @Bean
    public TutorialMenuInitializer tutorialMenuInitializer(WadaAddons wadaAddons,
                                                           TutorialSettings tutorialSettings,
                                                           Optional<TutorialPlayerDataProvider> tutorialPlayerDataProvider) {
        return new TutorialMenuInitializer(wadaAddons, tutorialSettings, tutorialPlayerDataProvider.orElse(null));
    }

}
