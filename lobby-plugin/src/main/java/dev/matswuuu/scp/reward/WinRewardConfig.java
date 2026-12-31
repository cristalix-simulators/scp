package dev.matswuuu.scp.reward;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class WinRewardConfig {

    @Positive
    private int xp;
    @Positive
    private int coins;
    @Positive
    private int xpRequirement;

}
