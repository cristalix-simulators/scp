package dev.matswuuu.scp;

import dev.matswuuu.scp.admin.MapConfigService;
import dev.matswuuu.scp.hud.HudService;
import dev.matswuuu.scp.hud.tab.TabService;
import dev.matswuuu.scp.hud.timer.GameTimerService;
import dev.matswuuu.scp.map.item.MapItemMenu;
import dev.matswuuu.scp.map.scp914.menu.SCP914RecipeMenu;
import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.player.StaminaService;

public class GameSCPMod extends SCPMod {

    @Override
    protected void registerBeans() {
        super.registerBeans();

        HudService hudService = registerBean(new HudService());
        registerBean(new GameTimerService(hudService));
        registerBean(new TabService());
        registerBean(new StaminaService());
        registerBean(new ItemHolderService());
        registerBean(new MapConfigService());
        registerBean(new SCP914Manager());
    }

    @Override
    public void init() {
        super.init();
        MapItemMenu.init();
        SCP914RecipeMenu.init();
    }

}