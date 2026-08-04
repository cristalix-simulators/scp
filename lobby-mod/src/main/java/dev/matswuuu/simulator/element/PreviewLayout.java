package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBox;
import dev.matswuuu.simulator.LootBoxData;
import dev.matswuuu.simulator.LootBoxReward;
import dev.matswuuu.simulator.LootBoxSettings;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.LazyVerticalScrollView;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PreviewLayout extends VerticalLayout {

    public static final int COLUMNS = 5;
    public static final int ROWS = 2;

    @Getter
    private final LazyVerticalScrollView<GridLayout> rewardScroll;

    public PreviewLayout(LootBox lootBox) {
        LootBoxSettings settings = lootBox.getSettings();
        LootBoxData data = lootBox.getData();

        Text titleText = new Text("Возможные награды");

        int rewardsCount = data.getRewardsCount();
        int columns = COLUMNS;
        int rows = Math.min((int) Math.ceil(rewardsCount / (double) columns), ROWS);
        int spacing = rewardsCount > columns * rows ? 10 : 14;

        this.rewardScroll = new LazyVerticalScrollView<>(GridLayout.class)
                .setDisableBarOnInactive(true)
                .setColor(settings.getSecondaryColor())
                .setSize(new V3(
                        columns * PreviewElement.SIZE.getX() + spacing * (columns - 1),
                        rows * PreviewElement.SIZE.getY() + spacing * (rows - 1)
                ));
        rewardScroll.setHasMoreData(() -> {
            boolean has = data.getRewardsCount() > rewardScroll.getChildCount();
            rewardScroll.getLoadingElement().setEnabled(has);
            return has;
        });
        rewardScroll.setOnLoadMore(() -> {
            int loadedCount = rewardScroll.getChildCount() - 1; // Ignore loadingElement

            boolean has = data.getRewardsCount() > rewardScroll.getChildCount();
            rewardScroll.getLoadingElement().setEnabled(has);

            Set<LootBoxReward> allRewards = data.getRewards();
            lootBox.loadRewards(loadedCount).thenAccept(loadedRewards -> {
                allRewards.addAll(loadedRewards);

                List<PreviewElement> elements = allRewards.stream()
                        .sorted(Comparator.comparingDouble(LootBoxReward::getProbability).reversed())
                        .map(reward -> new PreviewElement(settings, reward))
                        .collect(Collectors.toList());
                rewardScroll.clearChildren().onBatchReceived(elements);
            }).exceptionally(e -> {
                Enginex.log("Failed to load rewards");
                e.printStackTrace();
                return null;
            });
        });

        rewardScroll.getLayout()
                .setColumns(columns)
                .setSpacing(spacing);
        Container rewardScrollWrapper = new Container()
                .setSize(rewardScroll.getSize().add(new V3(rewardsCount > columns * rows ? 14 : 0, 0)))
                .addChild(rewardScroll);

        setSpacing(10);
        addChild(titleText, rewardScrollWrapper);
    }

}
