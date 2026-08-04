package dev.matswuuu.sprukkit.wada.phrases;

import gg.cristalix.wada.component.phrase.data.Phrase;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.function.BiConsumer;

@ConfigurationProperties("sprukkit.wada.phrases")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhrasesConfiguration {

    Map<String, String> global = Map.of();
    int globalKey = -1;

    @ConditionalOnMissingBean(name = "playerPhraseConsumer")
    @Bean
    public BiConsumer<Player, Phrase> playerPhraseConsumer() {
        return (_, _) -> {};
    }

}
