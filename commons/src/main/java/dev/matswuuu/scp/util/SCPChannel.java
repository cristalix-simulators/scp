package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.HashSet;

@UtilityClass
public class SCPChannel {

    private static final Collection<String> CHANNELS = new HashSet<>();
    public static final String NAMESPACE = "scp";
    public static final String DELIMITER = NAMESPACE + ":";

    public final String CLIENT_INFO = registerChannel("mtsw:info");

    public final String TIMER_UPDATE = registerChannel(DELIMITER + "timer-update");
    public final String GAME_STARTED = registerChannel(DELIMITER + "game-started");

    public final String GUN_SHOOT = registerChannel(DELIMITER + "gun-shoot");
    public final String GUN_RELOAD = registerChannel(DELIMITER + "gun-recharge");
    public final String MICRO_HID_STOP = registerChannel(DELIMITER + "mh-stop");

    public final String FLASH_GRENADE_EXPLODE = registerChannel(DELIMITER + "flash-grenade");

    public final String CAMOUFLAGE_SELECTION_OPEN = registerChannel(DELIMITER + "cmflg-open");
    public final String CAMOUFLAGE_SELECTION_CHOOSE = registerChannel(DELIMITER + "cmflg-choose");

    public final String ITEM_USE = registerChannel(DELIMITER + "item-use");
    public final String ITEM_REMOVE = registerChannel(DELIMITER + "item-remove");

    public final String PLAYER_CONFUSE = registerChannel(DELIMITER + "player-confuse");
    public final String GLOW = registerChannel(DELIMITER + "glow");

    public final String ADD_CORROSION = registerChannel(DELIMITER + "add-corrosion");
    public final String REMOVE_CORROSION = registerChannel(DELIMITER + "remove-corrosion");

    public final String SPAWN_DOORS = registerChannel(DELIMITER + "spawn-doors");
    public final String UPDATE_DOOR = registerChannel(DELIMITER + "upd-door");

    public final String SPAWN_ELEVATORS = registerChannel(DELIMITER + "spawn-elev");
    public final String OPEN_ELEVATOR_MENU = registerChannel(DELIMITER + "op-elev-menu");
    public final String ELEVATOR_UPDATE = registerChannel(DELIMITER + "elev-upd");
    public final String ELEVATOR_MENU_SELECT_TARGET = registerChannel(DELIMITER + "elev-select");

    public final String MAP_ITEM_MENU_OPEN = registerChannel(DELIMITER + "mapi-open");
    public final String ITEM_HOLDER_SPAWN = registerChannel(DELIMITER + "item-h-spawn");
    public final String ITEM_HOLDER_REMOVE = registerChannel(DELIMITER + "item-h-remove");
    public final String ITEM_HOLDER_UPDATE = registerChannel(DELIMITER + "item-h-update");

    public final String SCP_914_ADD = registerChannel(DELIMITER + "914-add");
    public final String SCP_914_SET_MODE = registerChannel(DELIMITER + "914-set-mode");
    public final String SCP_914_UPDATE = registerChannel(DELIMITER + "914-upd-mode");
    public final String SCP_914_START = registerChannel(DELIMITER + "914-start");
    public final String SCP_914_RECIPE_MENU_OPEN = registerChannel(DELIMITER + "914-recipe-open");

    public final String ITEM_SELECT_MENU_OPEN = registerChannel(DELIMITER + "item-sel-open");
    public final String ITEM_SELECT = registerChannel(DELIMITER + "item-select");

    // Game
    public final String UPDATE_TAB = registerChannel(DELIMITER + "tab");

    // ======= Cosmetics =======
    // Common
    public final String COSMETICS_PARTICLES_ADD = registerChannel(DELIMITER + "cms-part-add");
    public final String COSMETICS_PARTICLES_REMOVE = registerChannel(DELIMITER + "cms-part-rem");

    // Lobby
    public final String COSMETICS_MENU_OPEN = registerChannel(DELIMITER + "cms-open");
    public final String COSMETICS_MENU_UPDATE = registerChannel(DELIMITER + "cms-upd");
    public final String COSMETICS_CATEGORY_LOAD_REQUEST = registerChannel(DELIMITER + "cms-load-req");
    public final String COSMETICS_CATEGORY_LOAD = registerChannel(DELIMITER + "cms-load");
    public final String COSMETICS_BUY = registerChannel(DELIMITER + "cms-buy");
    public final String COSMETICS_EQUIP = registerChannel(DELIMITER + "cms-equ");
    public final String COSMETICS_REMOVE = registerChannel(DELIMITER + "cms-rem");

    public final String COSMETICS_LOOT_BOX_OPEN = registerChannel(DELIMITER + "cms-l-open");
    public final String COSMETICS_LOOT_BOX_REQUEST_LOAD = registerChannel(DELIMITER + "cms-l-rload");
    public final String COSMETICS_LOOT_BOX_LOAD = registerChannel(DELIMITER + "cms-l-load");
    public final String COSMETICS_LOOT_BOX_UNBOX = registerChannel(DELIMITER + "cms-l-ubx");
    public final String COSMETICS_LOOT_BOX_UNBOX_RESPONSE = registerChannel(DELIMITER + "cms-l-ubxr");

    // ======= Match =======
    public final String MATCH_MENU_OPEN = registerChannel(DELIMITER + "match-open");

    // ======= Map build =======
    public final String BUILD_STRUCTURE_PREVIEW = registerChannel(DELIMITER + "bld:prvw");
    public final String BUILD_STRUCTURE_PLACE = registerChannel(DELIMITER + "bld:plc");
    public final String OPEN_SCHEME_SELECTION_MENU = registerChannel(DELIMITER + "bld:ossm");
    public final String SELECT_SCHEME = registerChannel(DELIMITER + "bld:slsc");

    // ======= Admin =======
    public final String ADMIN_PANEL_OPEN = registerChannel(DELIMITER + "adm-open");
    public final String ROLE_INVENTORY_OPEN = registerChannel(DELIMITER + "role-inv");

    private String registerChannel(String channel) {
        if (CHANNELS.contains(channel)) {
            throw new IllegalArgumentException(String.format("Channel %s is already registered", channel));
        }
        CHANNELS.add(channel);
        return channel;
    }

}
