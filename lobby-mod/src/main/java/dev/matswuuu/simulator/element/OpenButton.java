package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBox;
import dev.matswuuu.simulator.LootBoxSettings;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.util.TextUtil;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class OpenButton extends Button {

    private final LootBox lootBox;

    public OpenButton(LootBox lootBox) {
        this.lootBox = lootBox;

        registerEvent(ButtonLeftActionEvent.class, event -> {
            setActiveInstant(false);
            lootBox.unbox();
        });
    }

    public void updateText() {
        LootBoxSettings settings = lootBox.getSettings();
        String emoji = settings.getCurrencyEmoji();

        int selectedAmount = lootBox.getSelectedAmount();
        double originalPrice = lootBox.getRawPrice(1) * selectedAmount;
        double price = lootBox.getPrice(selectedAmount);

        Function<Double, String> priceFormatter = settings.getPriceFormatter();
        String o = priceFormatter.apply(originalPrice);
        String p = priceFormatter.apply(price);

        if (originalPrice == price) {
            setText(String.format("Открыть за %s %s", emoji, p));
        } else {
            setText(String.format("Открыть за %s §7§m%s§r %s", emoji, o, p));
        }
    }

    public CompletableFuture<Void> error(String errorMessage) {
        setText(TextUtil.truncateMessage(errorMessage, (int) getSizeX(), false));
        setActiveInstant(false);
        setButtonColor(ButtonColor.RED);

        CompletableFuture<Void> future = new CompletableFuture<>();
        Enginex.getTimerManager().after(3, task -> {
            setActiveInstant(true);
            setButtonColor(ButtonColor.BLUE);
            updateText();
            future.complete(null);
        });

        return future;
    }

}
