package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.*;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class RollControllerElement extends VerticalLayout {

    private final LootBox lootBox;

    private final List<RollElement> rolls = new ArrayList<>();
    private final Button stopButton;

    // Flag for checking if auto opening is still enabled
    private boolean autoOpening = false;

    public RollControllerElement(LootBox lootBox) {
        this.lootBox = lootBox;

        LootBoxSettings settings = lootBox.getSettings();
        LootBoxData data = lootBox.getData();
        Set<LootBoxReward> rewards = data.getRewards();

        VerticalLayout rollLayout = new VerticalLayout()
                .setSpacing(14);

        List<Integer> amounts = settings.getAmounts();
        int maxRolls = amounts.get(amounts.size() - 1);
        for (int i = 0; i < maxRolls; i++) {
            RollElement roll = new RollElement(settings, rewards);
            rolls.add(roll);
            rollLayout.addChild(roll);
        }

        VerticalLayout layout = new VerticalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(
                        new Text("\uE0DB").setOriginAndAlign(Relative.CENTER),
                        rollLayout,
                        new Text("\uE0DC").setOriginAndAlign(Relative.CENTER)
                );

        this.stopButton = new Button()
                .setText("Остановить")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(layout.getSizeX(), 38))
                .setEnabled(false);
        stopButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            autoOpening = false;
            stopButton.setActiveInstant(false);
        });

        setSpacing(14);
        addChild(layout, stopButton);
    }

    public void setEnabledRolls(int count) {
        int maxIndex = count - 1;
        for (int i = 0; i < rolls.size(); i++) {
            rolls.get(i).setEnabled(i <= maxIndex);
        }
    }

    public void initPreviewRewards() {
        for (RollElement roll : rolls) {
            roll.initPreviewRewards();
        }
//        menu.updateItem();
    }

    private void roll(boolean fast, boolean auto, List<LootBoxReward> items) {
        this.autoOpening = auto;

        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            RollElement roll = rolls.get(i);
            LootBoxReward itemId = items.get(i);

            if (roll.isEnabled()) {
                CompletableFuture<Void> future = new CompletableFuture<>();
                futures.add(future);
                roll.roll(fast, itemId).onStop((e) -> future.complete(null));
            }
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).thenRun(() -> {
            if (autoOpening) {
                lootBox.unbox();
            } else {
                stopButton.setEnabled(false);
                lootBox.stopUnboxing();
            }
        });
    }

    public void roll(List<LootBoxReward> rewards,
                     int selectedAmount,
                     RollSpeed selectedSpeed) {
        setEnabledRolls(selectedAmount);

        LootBoxSettings settings = lootBox.getSettings();
        List<RollSpeed> availableSpeeds = settings.getRollSpeeds();
        boolean fast = selectedSpeed == RollSpeed.FAST ||
                (selectedSpeed == RollSpeed.AUTO && availableSpeeds.contains(RollSpeed.FAST));
        boolean auto = selectedSpeed == RollSpeed.AUTO;

        stopButton.setEnabled(selectedSpeed == RollSpeed.AUTO);
        stopButton.setActiveInstant(true);
        roll(fast, auto, rewards);
    }

}
