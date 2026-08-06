package dev.matswuuu.sprukkit.wada.phrases;

import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.phrase.data.Phrase;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PhrasesInitializer {

    PhrasesConfiguration phrasesConfiguration;
    BiConsumer<Player, Phrase> playerPhraseConsumer;
    Wada wada;

    @PostConstruct
    public void init() {
        var phrasesModule = wada.getPhraseManager();
        phrasesModule.setOnPlayerPhrase(playerPhraseConsumer);

        var globalPhrases = phrasesConfiguration.getGlobal().entrySet().stream()
                .map(e ->
                        Phrase.builder()
                                .id(e.getKey())
                                .text(e.getValue())
                                .build()
                )
                .toList();
        if (!globalPhrases.isEmpty()) {
            phrasesModule.enable(globalPhrases, phrasesConfiguration.getGlobalKey());
        }
    }

}
