package dev.matswuuu.scp.lobby.plugin.wada;

import dev.matswuuu.sprukkit.configuration.wada.phrases.PhrasesConfiguration;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import ru.cristalix.wada.Wada;

import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PhrasesConsumerConfiguration {

    PhrasesConfiguration phrasesConfiguration;

    @Bean
    public BiConsumer<Player, String> playerPhraseConsumer(CooldownService cooldownService) {
        return (player, id) -> {
            cooldownService.cacheExecute(player.getName(), "phrase", () -> {
                var phrase = phrasesConfiguration.getGlobal().get(id);
                Bukkit.broadcast(new TextComponent(String.format("%s: %s", player.getName(), phrase)));
            }, 2, TimeUnit.SECONDS);
        };
    }

}
