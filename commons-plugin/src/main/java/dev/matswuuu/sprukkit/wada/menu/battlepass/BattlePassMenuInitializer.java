package dev.matswuuu.sprukkit.wada.menu.battlepass;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.battlepass.BattlePassDataProvider;
import dev.matswuuu.wada.menu.battlepass.BattlePassInfoProvider;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePassMenuInitializer {

    WadaAddons wadaAddons;
    BattlePassSettings battlePassSettings;
    BattlePassDataProvider dataProvider;
    BattlePassInfoProvider infoProvider;

    @PostConstruct
    public void init() {
        var battlePassMenu = wadaAddons.getMenuManager().getBattlePassMenu();
        battlePassMenu.setBattlePassSettings(battlePassSettings);
        battlePassMenu.setPlayerDataProvider(dataProvider);
        battlePassMenu.setInfoProvider(infoProvider);
    }

}
