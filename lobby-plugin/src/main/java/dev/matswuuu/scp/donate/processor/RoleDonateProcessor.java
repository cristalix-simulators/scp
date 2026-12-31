package dev.matswuuu.scp.donate.processor;

import dev.matswuuu.scp.donate.DonateProcessor;
import dev.matswuuu.scp.donate.PurchaseData;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.RoleService;

public class RoleDonateProcessor implements DonateProcessor<SCPGamePlayer, Void> {

    private final RoleService roleService;

    public RoleDonateProcessor(RoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public boolean process(SCPGamePlayer gamePlayer, PurchaseData<Void> purchaseData) {
        String productId = purchaseData.id();
        if (roleService.getRole(productId) == null) return false;

        gamePlayer.getRoles().add(productId);
        return true;
    }

}
