package dev.matswuuu.scp.plugin.wada;

import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.wada.WadaCustomizer;
import dev.matswuuu.sprukkit.wada.phrases.PhrasesConfiguration;
import gg.cristalix.wada.component.hud.data.ItemTooltip;
import gg.cristalix.wada.component.phrase.data.Phrase;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

@Configuration
public class SCPWadaConfiguration {

    @Bean
    public WadaCustomizer itemTooltipCustomizer() {
        return wada -> {
            var itemTooltip = ItemTooltip.builder().build();
            wada.getHudManager().enableHudElement(itemTooltip);
        };
    }

//    @Bean
//    public BiConsumer<Player, Phrase> playerPhraseConsumer(CooldownService cooldownService) {
//        return (player, phrase) -> {
//            if (player.getUniqueId().equals(UUID.fromString("863f142e-9e24-11ed-b54b-1cb72cb014ae"))) return;
//            if (player.getUniqueId().equals(UUID.fromString("6b0683d2-c78e-11ef-88db-1cb72cb014ae"))) return;
//            cooldownService.cacheExecute(player.getName(), "phrase", () -> {
//                Bukkit.broadcast(new TextComponent(String.format("%s: %s", player.getName(), phrase.getText())));
//            }, 5, TimeUnit.SECONDS);
//        };
//    }

}
