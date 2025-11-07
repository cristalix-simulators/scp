package dev.matswuuu.scp.plugin.player;

public enum PlayerState {
    // Cancels PlayerDropItemEvent, InventoryClickEvent, PlayerItemHeldEvent, etc.
    SLOT_FOCUSED,

    INVULNERABLE,
    UNLIMITED_STAMINA,

    // Related to items
    FLASHED,
    HEALING,

    TIED,

    GUN_RECHARGING,
    SHOT_RECENTLY,

    SCP_207,

    // Related to SCP roles
    SCP_173_BLINKING,

    SCP_106_CORROSION,
    SCP_106_INJURY
}
