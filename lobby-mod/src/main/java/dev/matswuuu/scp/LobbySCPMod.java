package dev.matswuuu.scp;

import dev.matswuuu.scp.admin.AdminMenu;
import dev.matswuuu.scp.admin.AdminPanelOpenPayload;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.lootbox.LootBoxManager;
import dev.matswuuu.scp.inventory.InventoryMenu;

public class LobbySCPMod extends SCPMod {

    @Override
    public void init() {
        super.init();
        AdminMenu.init();
        InventoryMenu.init();
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
        registerBean(new CosmeticsService());
        registerBean(new LootBoxManager());
    }

}
