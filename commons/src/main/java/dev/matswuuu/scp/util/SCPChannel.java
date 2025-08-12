package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.HashSet;

@UtilityClass
public class SCPChannel {

    private static final Collection<String> CHANNELS = new HashSet<>();
    public static final String NAMESPACE = "scp:";

    public final String CLIENT_INFO = registerChannel(NAMESPACE + "info");

    public final String TIMER_UPDATE = registerChannel(NAMESPACE + "timer-update");

    public final String GUN_SHOOT = registerChannel(NAMESPACE + "gun-shoot");
    public final String GUN_RELOAD = registerChannel(NAMESPACE + "gun-recharge");
    public final String MICRO_HID_STOP = registerChannel(NAMESPACE + "mh-stop");

    public final String FLASH_GRENADE_EXPLODE = registerChannel(NAMESPACE + "flash-grenade");

    public final String CAMOUFLAGE_SELECTION_OPEN = registerChannel(NAMESPACE + "cmflg-open");
    public final String CAMOUFLAGE_SELECTION_CHOOSE = registerChannel(NAMESPACE + "cmflg-choose");

    public final String ITEM_USE = registerChannel(NAMESPACE + "item-use");
    public final String ITEM_REMOVE = registerChannel(NAMESPACE + "item-remove");

    public final String PLAYER_CONFUSE = registerChannel(NAMESPACE + "player-confuse");
    public final String GLOW = registerChannel(NAMESPACE + "glow");

    public final String ADD_CORROSION = registerChannel(NAMESPACE + "add-corrosion");
    public final String REMOVE_CORROSION = registerChannel(NAMESPACE + "remove-corrosion");

    public final String SPAWN_DOORS = registerChannel(NAMESPACE + "spawn-doors");
    public final String UPDATE_DOOR = registerChannel(NAMESPACE + "upd-door");

    public final String SPAWN_ELEVATORS = registerChannel(NAMESPACE + "spawn-elev");
    public final String OPEN_ELEVATOR_MENU = registerChannel(NAMESPACE + "op-elev-menu");
    public final String ELEVATOR_UPDATE = registerChannel(NAMESPACE + "elev-upd");
    public final String ELEVATOR_MENU_SELECT_TARGET = registerChannel(NAMESPACE + "elev-select");

    public final String ITEM_HOLDER_SPAWN = registerChannel(NAMESPACE + "item-h-spawn");
    public final String ITEM_HOLDER_REMOVE = registerChannel(NAMESPACE + "item-h-remove");
    public final String ITEM_HOLDER_UPDATE = registerChannel(NAMESPACE + "item-h-update");

    public final String SCP_914_ADD = registerChannel(NAMESPACE + "914-add");
    public final String SCP_914_SET_MODE = registerChannel(NAMESPACE + "914-set-mode");
    public final String SCP_914_UPDATE = registerChannel(NAMESPACE + "914-upd-mode");
    public final String SCP_914_START = registerChannel(NAMESPACE + "914-start");

    public final String ITEM_SELECT_MENU_OPEN = registerChannel(NAMESPACE + "item-sel-open");
    public final String ITEM_SELECT = registerChannel(NAMESPACE + "item-select");

    // Lobby
    public final String ADMIN_PANEL_OPEN = registerChannel(NAMESPACE + "adm-open");
    public final String ROLE_INVENTORY_OPEN = registerChannel(NAMESPACE + "role-inv");

    private String registerChannel(String channel) {
        if (CHANNELS.contains(channel)) {
            throw new IllegalArgumentException(String.format("Channel %s is already registered", channel));
        }
        CHANNELS.add(channel);
        return channel;
    }

}
