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

    public final String ITEM_USE = registerChannel(NAMESPACE + "item-use");
    public final String ITEM_REMOVE= registerChannel(NAMESPACE + "item-remove");

    public final String PLAYER_CONFUSE = registerChannel(NAMESPACE + "player-confuse");
    public final String GLOW = registerChannel(NAMESPACE + "glow");

    public final String ADD_CORROSION = registerChannel(NAMESPACE + "add-corrosion");
    public final String REMOVE_CORROSION = registerChannel(NAMESPACE + "remove-corrosion");

    private String registerChannel(String channel) {
        assert !CHANNELS.contains(channel);
        return channel;
    }

}
