package dev.matswuuu.scp.element;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.game.Minecraft;
import dev.xdark.clientapi.opengl.GlStateManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Generated;
import lombok.val;

public class WorldTextElement extends VerticalLayout {

    public WorldTextElement(String string) {
        val text = new Text(string)
                .setOrigin(Relative.CENTER)
                .setAlign(new V3(0.5, 0.5, 0.5))
                .setPosZ(-0.02);
    
        setInset(14);
        setOutline(16.65);
        setScale(0.16);
        setColor(Palette.WORLD_GRAY);
        setOrigin(new V3(0.5, 0.5, 0.5));
        setWorldRenderDistance(32);
        addChild(text);
        setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
    }

}
