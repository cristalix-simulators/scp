package dev.matswuuu.scp.cosmetics;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum CosmeticsRarity {
    COMMON(null),
    UNCOMMON("GREEN_LIGHT"),
    RARE("BLUE_LIGHT"),
    EPIC("PURPLE_LIGHT"),
    LEGENDARY("YELLOW_LIGHT"),
    MYTHIC("RED_LIGHT");

    String color;

}
