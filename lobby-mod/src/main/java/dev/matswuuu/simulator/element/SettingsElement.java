package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBox;
import dev.matswuuu.simulator.LootBoxData;
import dev.matswuuu.simulator.LootBoxSettings;
import dev.matswuuu.simulator.RollSpeed;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.Switcher;
import gg.cristalix.enginex.event.element.SwitcherUpdateEvent;
import gg.cristalix.enginex.math.V3;

import java.util.List;
import java.util.stream.Collectors;

public class SettingsElement extends VerticalLayout {

    private final LootBox lootBox;

    private final Switcher amountSwitcher;
    private final Switcher speedSwitcher;

    private boolean active;

    public SettingsElement(LootBox lootBox) {
        this.lootBox = lootBox;

        this.amountSwitcher = getAmountSwitcher(lootBox);
        this.speedSwitcher = getSpeedSwitcher(lootBox);
        HorizontalLayout switcherLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(amountSwitcher, speedSwitcher);

        addChild(switcherLayout);
    }

    private void resizeElements(Switcher switcher) {
        List<Switcher.SwitcherElement> elements = switcher.getSwitcherElements();
        double sizeX = switcher.getSizeX() / elements.size();
        for (Switcher.SwitcherElement element : elements) {
            element.setSizeX(sizeX);
        }
        switcher.setSelectedInstant(switcher.getSelected());
    }

    private void setActive(Switcher switcher, boolean active) {
        List<Switcher.SwitcherElement> elements = switcher.getSwitcherElements();
        for (Switcher.SwitcherElement element : elements) {
            element.setActive(active);
        }
    }

    private Switcher getAmountSwitcher(LootBox lootBox) {
        LootBoxSettings settings = lootBox.getSettings();
        LootBoxData data = lootBox.getData();

        List<Integer> amounts = settings.getAmounts();
        List<String> formattedAmounts = amounts.stream()
                .map(amount -> "x" + amount)
                .collect(Collectors.toList());

        Switcher amountSwitcher = new Switcher(formattedAmounts)
                .setSize(new V3(244, 38));
        amountSwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            int amount = amounts.get(event.getIndex());
            if (!data.getAvailableAmounts().contains(amount)) {
                if (settings.isDonateModal()) {
                    lootBox.confirm("", () -> {});
                }
                return;
            }

            lootBox.setSelectedAmount(amount);
        });

        resizeElements(amountSwitcher);

        return amountSwitcher;
    }

    private Switcher getSpeedSwitcher(LootBox lootBox) {
        LootBoxSettings settings = lootBox.getSettings();
        LootBoxData data = lootBox.getData();

        List<RollSpeed> speeds = settings.getRollSpeeds();
        List<String> formattedSpeeds = speeds.stream()
                .map(RollSpeed::getDisplayName)
                .collect(Collectors.toList());

        Switcher speedSwitcher = new Switcher(formattedSpeeds)
                .setSize(new V3(340, 38));
        speedSwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            RollSpeed rollSpeed = speeds.get(event.getIndex());
            if (!data.getAvailableSpeeds().contains(rollSpeed)) {
                if (settings.isDonateModal()) {
                    lootBox.confirm("", () -> {});
                }
                return;
            }

            lootBox.setSelectedSpeed(rollSpeed);
        });

        resizeElements(speedSwitcher);

        return speedSwitcher;
    }

    public boolean isActive() {
        return active;
    }

    public SettingsElement setActiveInstant(boolean active) {
        this.active = active;
        setActive(amountSwitcher, active);
        setActive(speedSwitcher, active);
        return this;
    }

}
