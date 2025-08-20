package dev.matswuuu.scp.lootcase;

import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.block.Blocks;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.model.ItemCameraTransforms;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender3d;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;

public class LootCaseMenu extends GuiScreenResize<VerticalLayout> {

    ItemStack BitemStack = ItemBuilder.builder(Item.of(Blocks.STONE.getId()))
            .get();
    ItemStack SitemStack = ItemBuilder.builder(Item.of(Blocks.GOLD_BLOCK.getId()))
            .get();

    public LootCaseMenu() {
        super(new VerticalLayout());

        val itemRender = new TestR();
        itemRender.setItem(BitemStack)
                .setSize(new V3(512, 512))
//                .setRotation(new V3(-15, 45, 0))
                ;

//        SimpleAnimation.playRotation(
//                itemRender,
//                new V3(15, 345, 0),
//                1,
//                EasingFunc.EASE_OUT_EXPO
//        ).setRepeat(true);
        rotate(itemRender);

        val openButton = new Button("open");
        openButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            Animation.stop(itemRender, "simple_rotation");
            rotate2(itemRender, 1.3);
        });

        getRootElement()
                .setSpacing(48)
                .addChild(itemRender, openButton);
    }

    private <T extends AbstractElement<T>> void rotate(T element) {
        val y = element.getRotation().getY() % 360;
        element.setRotationY(y);
        SimpleAnimation.playRotation(
                element,
                new V3(5, y - 345, 0),
                1,
                EasingFunc.EASE_IN_OUT_ELASTIC
        ).onComplete(this::rotate);
    }

    private AnimationClip<?> rotatea(TestR element, double duration) {
        val y = element.getRotation().getY() % 360;
        element.setRotationY(y);
        return SimpleAnimation.playRotation(
                element,
                new V3(5, y - 345, 0),
                duration,
                x -> x
        );
    }

    private void playRotation(TestR element, double duration) {
        rotatea(element, duration).onComplete(__ -> playRotation(element, duration));
    }

    private void rotate2(TestR element, double duration) {
        val y = element.getRotation().getY() % 360;
        element.setRotationY(y);
        rotatea(element, duration).onComplete(__ -> {
            val nextDuration = duration - 0.3;
            if (nextDuration <= 0) {
                playRotation(element, 1);

                val original = element.getItemScale();
                Animation.play(element, "scale", 0.6, EasingFunc.EASE_OUT_EXPO, (___, progress) -> {
                    if (progress >= 0.9 && !Animation.hasAnimation(element, "s")) {
                        System.out.println(123);
                        go(element);
                    } else {
                        val scale = MathUtil.calculateDifference(original, new V3(1024, 1024, 1024));
                        element.setItemScale(scale);
                    }
                });
            } else {
                rotate2(element, nextDuration);
            }
        });
    }

    private void go(TestR element) {
        val original = element.getItemScale();
        Animation.play(element, "s", 0.5, EasingFunc.EASE_IN_CUBIC, (___, progress) -> {
            val scale = MathUtil.calculateDifference(original, new V3(512, 512, 512), progress);
            element.setItemScale(scale);
        }).onComplete(__ -> {
            element.setItem(SitemStack);

            val original2 = element.getItemScale();
            Animation.play(element, "s", 0.5, EasingFunc.EASE_OUT_CUBIC, (___, progress) -> {
                val scale = MathUtil.calculateDifference(original2, new V3(1024, 1024, 1024), progress);
                element.setItemScale(scale);
            }).onComplete(___ -> Animation.play(
                    element,
                    "wait",
                    0.1,
                    (e, p) -> {}
            )).onComplete(___ -> element.setItem(BitemStack));
        });
    }

    @Accessors(chain = true)
    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class TestR extends ItemRender3d {

        V3 itemScale = new V3(512, 512, 512);

        @Override
        public void render(double partialTicks, double mouseX, double mouseY) {
            if (item == null) return;

            applyColor();
            GlStateManager.pushMatrix();
            GlStateManager.scale(itemScale.getX(), itemScale.getY(), itemScale.getZ());
            Enginex.getClientApi().renderItem().renderItem(item, ItemCameraTransforms.Type.GROUND);
            GlStateManager.popMatrix();
        }
    }

}
