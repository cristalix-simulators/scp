package dev.matswuuu.scp.hud;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.inventory.WindowClick;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.Overlay;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GunHudService implements Manager {

    VerticalLayout bulletsLayout = new VerticalLayout();

    private int countBullets(String bulletType) {
        val player = Enginex.getPlayer();
        val playerInventory = player.getInventory();

        var totalBullets = 0;
        for (var slot = 0; slot < 36; slot++) {
            val itemStack = playerInventory.getStackInSlot(slot);
            val nbt = itemStack.getTagCompound();
            if (nbt == null) continue;

            val itemName = nbt.getString(ItemNBT.NAME);
            val itemType = nbt.getString(ItemNBT.TYPE);
            if (itemType.equals(ItemNBT.BULLET_TYPE) && itemName.equals(bulletType)) {
                totalBullets += itemStack.getCount();
            }
        }

        return totalBullets;
    }

    @Override
    public void initialize() {
        val bulletsText = new Text();

        bulletsLayout.setInset(12)
                .setColor(Palette.BLACK_62)
                .setCarveSize(2)
                .setPos(new V3(364 / 2D + 10, -2))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.BOTTOM)
                .addChild(bulletsText)
                .setTooltip(SCPi18n.SCP_GAME_HUD_BULLETS);
        Overlay.add(bulletsLayout);

        bulletsText.registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val playerInventory = player.getInventory();

            val currentItem = playerInventory.getCurrentItem();
            val itemNbt = currentItem.getTagCompound();
            if (itemNbt == null) {
                bulletsLayout.setEnabled(false);
                return;
            }

            val type = itemNbt.getString(ItemNBT.TYPE);
            if (type.equals(ItemNBT.GUN_TYPE)) {
                val gunBullets = itemNbt.getInteger(ItemNBT.GUN_BULLETS);
                val bulletType = itemNbt.getString(ItemNBT.GUN_BULLET_TYPE);
                val totalBullets = countBullets(bulletType);

                bulletsText.setValue(String.format("%s/%s", gunBullets, totalBullets));
                bulletsLayout.setEnabled(true);
            } else if (type.equals(ItemNBT.MICRO_HID_TYPE)) {
                val gunBullets = itemNbt.getInteger(ItemNBT.GUN_BULLETS);
                bulletsText.setValue(String.valueOf(gunBullets));
                bulletsLayout.setEnabled(true);
            } else {
                bulletsLayout.setEnabled(false);
            }
        });
    }

}
