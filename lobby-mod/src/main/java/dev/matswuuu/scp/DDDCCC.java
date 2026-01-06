package dev.matswuuu.scp;

import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.scp.cosmetics.lootbox.RewardElement;
import dev.matswuuu.simulators.LootBoxReward;
import dev.matswuuu.simulators.LootBoxSettings;
import dev.matswuuu.simulators.RollSpeed;
import dev.matswuuu.simulators.element.RollElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.chat.SpecialChat;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.render.context.type.Overlay;
import lombok.val;

import java.util.HashSet;
import java.util.TreeMap;
import java.util.function.Function;

@Component
public class DDDCCC implements Manager {

    boolean enabled;

    @Override
    public void syncInitialize() {
        val e = new AbstractElement[]{
            verticalLayout().setOriginAndAlign(Relative.TOP_LEFT),
            verticalLayout().setOriginAndAlign(Relative.TOP),
            verticalLayout().setOriginAndAlign(Relative.TOP_RIGHT)
        };

        Enginex.registerEvent(ChatSend.class, event -> {
            if (event.getMessage().equals("/casino")) {
                if (enabled) {
                    enabled = false;
                    Overlay.remove(e);
                } else {
                    enabled = true;
                    Overlay.add(e);
                }
            }
        });
    }

    private VerticalLayout verticalLayout() {
        val amounts = CollectionUtils.setOf(1, 3, 5);
        val speeds = CollectionUtils.setOf(RollSpeed.DEFAULT, RollSpeed.FAST);
        val rarityColors = new TreeMap<Double, Color>();
        rarityColors.put(0.6, null);
        rarityColors.put(0.4, Palette.GREEN_LIGHT);
        rarityColors.put(0.25, Palette.BLUE);
        rarityColors.put(0.1, Palette.PURPLE_LIGHT);
        rarityColors.put(0.0, Palette.YELLOW_LIGHT);

        val settings = new LootBoxSettings()
                .setTitle("Лутбокс с косметикой")
                .setRollSpeeds(speeds)
                .setAmounts(amounts)
                .setCurrencyEmoji("\uE03D")
                .setBackgroundColor(Palette.GRAY_DARK)
                .setRarityColorProvider((Function<RewardElement, Color>) lootBoxReward ->
                        rarityColors.floorEntry(lootBoxReward.getProbability()).getValue());

        val set = new HashSet<LootBoxReward>();
        for (int i = 0; i < 15; i++) {
            val rew = new RewardElement(String.valueOf(i), i * 0.01, new TagProperties(){{
                setEmoji("\uE21A");
            }});
            set.add(rew);
        }

        val layout = new VerticalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.CENTER);

        for (int i = 0; i < 50; i++) {
            val r = new RollElement(settings, set);
            val rew = new RewardElement(String.valueOf(i), i * 0.01, new TagProperties(){{
                setEmoji("\uE21A");
            }});
            r(r, rew);
            layout.addChild(r);
        }
        return layout;
    }

    private void r(RollElement rr, RewardElement r) {
        rr.initPreviewRewards();
        rr.roll(false, r).onStop(e -> r(rr, r));
    }

}
