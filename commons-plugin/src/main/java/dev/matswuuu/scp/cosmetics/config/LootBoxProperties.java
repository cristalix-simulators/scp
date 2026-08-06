package dev.matswuuu.scp.cosmetics.config;

import dev.matswuuu.config.bukkit.itemstack.ItemStackProperties;
import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import dev.matswuuu.scp.util.ProbabilityMap;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootBoxProperties {

    @NotBlank
    String location;
    @NotBlank
    ItemStackProperties model;
    @NotBlank
    String title;
    @NotNull
    Vector size;
    boolean donate;
    @NotEmpty
    Map<Integer, Double> priceMap;
    @NotEmpty
    List<LootBoxReward> rewards;

    public List<LootBoxReward> getRewards() {
        return rewards.stream()
                .sorted(Comparator.comparingDouble(LootBoxReward::getProbability).reversed())
                .toList();
    }

    public ProbabilityMap<LootBoxReward> getProbabilityMap() {
        return new ProbabilityMap<>(rewards, LootBoxReward::getProbability);
    }

}
