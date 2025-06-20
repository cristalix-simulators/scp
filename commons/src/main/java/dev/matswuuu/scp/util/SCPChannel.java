package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.HashSet;

@UtilityClass
public class SCPChannel {

    private static final Collection<String> CHANNELS = new HashSet<>();

    public final String CLIENT_INFO = registerChannel("scp:info");

    public final String TIMER_UPDATE = registerChannel("scp:timer-update");

    public final String GUN_SHOOT = registerChannel("scp:gun-shoot");

    public final String CONSUMABLE_ITEM_USE = registerChannel("scp:consumable-item");

    public final String GLOW = registerChannel("scp:glow");

    private String registerChannel(String channel) {
        assert !CHANNELS.contains(channel);
        return channel;
    }

}
