package dev.matswuuu.scp.map;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.math.RayTraceResult;
import dev.xdark.clientapi.math.Vec3d;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.ButtonReleaseActionEvent;
import gg.cristalix.enginex.event.element.ButtonRightActionEvent;
import gg.cristalix.enginex.event.input.MouseClickEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.util.EntityUtil;
import lombok.val;

public class WorldButton extends Button implements WorldObject {

    public WorldButton(String text) {
        super(text, ButtonColor.GRAY);
        setCarveSize(2);
        setOutline(4);
        setSize(new V3(16, 16));
        setOrigin(new V3(0.5, 0.5, 0.5));

        textElement.setAutoSkip(16)
                .setScale(0.16)
                .setPosZ(-0.01);
    }

    public WorldButton() {
        this("");
    }

    @Override
    protected void setupListeners() {
        registerEvent(HoverEvent.class, event -> {
            if (!active) return;
            if (Enginex.getPlayer().isSpectator()) return;
            if (Enginex.getScreen() != null) return;
            updateColor();
        });
        registerEvent(MouseClickEvent.class, event -> {
            if (!active) return;
            if (Enginex.getPlayer().isSpectator()) return;
            if (Enginex.getScreen() != null) return;

            val rayTrace = Enginex.getMinecraft().getMouseOver();
            if (rayTrace.getType() != RayTraceResult.Type.BLOCK) return;

            if (playSound) SoundPlayer.play(clickSound, 0.6f);
            smoothChangeColor(buttonColor.getActiveColor(), 0.06);
            Animation.play(getGenericThis(), "interactive", 0.06, (e, progress) -> {
            }).onComplete(element1 -> updateColor());

            val mouse = event.getMouse();
            fireEvent(new ButtonActionEvent(this, mouse));
            switch (mouse) {
                case 0:
                    fireEvent(new ButtonLeftActionEvent(this));
                    break;
                case 1:
                    fireEvent(new ButtonRightActionEvent(this));
                    break;
                case 2:
                    fireEvent(new ButtonReleaseActionEvent(this));
                    break;
            }
        });
    }

    @Override
    public boolean getHover3d() {
        int maxDistance = 4;
        EntityPlayerSP player = Enginex.getPlayer();
        Vec3d ray = player.getLookVec();
        V3 point1 = new V3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
        V3 point2 = point1.add(ray.getX() * maxDistance, ray.getY() * maxDistance, ray.getZ() * maxDistance);

        V3 size = getSize().multiply(getAbsoluteScale());
        V3 square1 = new V3();
        V3 square2 = square1.add(size.getX(), 0, 0);
        V3 square3 = square1.add(0, size.getY(), 0);

        V3 absolutePos = getAbsolutePos();
        double angle = getAbsoluteRotation().getY();
        square1 = square1.rotateY(angle).add(absolutePos);
        square2 = square2.rotateY(angle).add(absolutePos);
        square3 = square3.rotateY(angle).add(absolutePos);

        return MathUtil.intersectRayWithSquare(point1, point2, square1, square2, square3);
    }

}
