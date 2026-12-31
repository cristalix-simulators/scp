package dev.matswuuu.scp.map;

import dev.xdark.clientapi.block.Blocks;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.opengl.RenderHelper;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.item.ItemRender3d;
import gg.cristalix.enginex.event.tick.PostTransformEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.V3;
import org.lwjgl.opengl.GL11;

public class FakeBlock3dRender extends ItemRender3d {

    private static final ItemStack IRON_BLOCK = ItemStack.of(Item.of(Blocks.IRON_BLOCK.getId()), 1, 0);

    public FakeBlock3dRender() {
        setItem(IRON_BLOCK);
        setOrigin(new V3(0.5, 0.5, 0.5));
        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreTransformEvent.class, event -> {
            GlStateManager.pushMatrix();
            GlStateManager.scale(1, -1, 1);
            GlStateManager.enableRescaleNormal();
            RenderHelper.enableStandardItemLighting();
            GlStateManager.popMatrix();

            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        });
        registerEvent(PreRenderEvent.class, event -> {
            Enginex.getMinecraft().getEntityRenderer().enableLightmap();
        });
        registerEvent(PostTransformEvent.class, event -> {
            GlStateManager.disableRescaleNormal();
            RenderHelper.disableStandardItemLighting();
            Enginex.getMinecraft().getEntityRenderer().disableLightmap();
            GlStateManager.disableBlend();
        });
    }

}
