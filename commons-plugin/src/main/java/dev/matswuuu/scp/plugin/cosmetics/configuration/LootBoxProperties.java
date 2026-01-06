package dev.matswuuu.scp.plugin.cosmetics.configuration;

import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import dev.matswuuu.scp.plugin.util.ProbabilityMap;
import dev.matswuuu.sprukkit.configuration.bukkit.ItemStackProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Validated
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
