package dev.matswuuu.sprukkit.wada.menu.tutorial;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.TutorialPlayerDataProvider;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TutorialMenuInitializer {

    WadaAddons wadaAddons;
    TutorialSettings tutorialSettings;
    TutorialPlayerDataProvider tutorialPlayerDataProvider;

    @PostConstruct
    public void init() {
        var tutorialMenu = wadaAddons.getMenuManager().getTutorialMenu();
        tutorialMenu.setTutorialSettings(tutorialSettings);
        if (tutorialPlayerDataProvider != null) {
            tutorialMenu.setPlayerDataProvider(tutorialPlayerDataProvider);
        }
    }

}
