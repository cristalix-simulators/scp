package dev.matswuuu.scp.plugin.player;

import dev.matswuuu.scp.SCPi18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PlayerState {
    // Cancels PlayerDropItemEvent, InventoryClickEvent, PlayerItemHeldEvent, etc.
    SLOT_FOCUSED,

    INVULNERABLE,
    UNLIMITED_STAMINA,
    FLASHED_INVULNERABLE,

    // Related to items
    FLASHED,
    HEALING,

    TIED,

    GUN_RECHARGING,
    SHOT_RECENTLY,

    SCP_207(SCPi18n.SCP_ITEM_SCP_207_LOCALIZED_NAME),

    // Related to SCP roles
    SCP_173_BLINKING,

    SCP_106_CORROSION(SCPi18n.SCP_GAME_PLAYER_STATE_SCP_106_CORROSION),
    SCP_106_INJURY;

    String localizedName;

    PlayerState(String localizedName) {
        this.localizedName = localizedName;
    }

    PlayerState() {
        this(null);
    }

}
