package dev.matswuuu.sprukkit.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PlayerConnection;
import org.apache.commons.codec.digest.DigestUtils;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.*;

@UtilityClass
public class PlayerUtil {

    public final String SKIN_URL_PATTERN = "https://webdata.c7x.dev/textures/skin/%s";
    public final String CAPE_URL_PATTERN = "https://webdata.c7x.dev/textures/cape/%s";

    public EntityPlayer getEntity(Player player) {
        return ((CraftPlayer) player).getHandle();
    }

    public EntityPlayer getEntity(UUID playerId) {
        return getEntity(Bukkit.getPlayer(playerId));
    }

    public EntityPlayer getEntity(String playerName) {
        return getEntity(Bukkit.getPlayer(playerName));
    }

    public EntityPlayer getEntity(GamePlayer gamePlayer) {
        return getEntity(gamePlayer.getPlayer());
    }

    public PlayerConnection getConnection(Player player) {
        return getEntity(player).playerConnection;
    }

    public PlayerConnection getConnection(UUID playerId) {
        return getConnection(Bukkit.getPlayer(playerId));
    }

    public PlayerConnection getConnection(String playerName) {
        return getConnection(Bukkit.getPlayer(playerName));
    }

    public PlayerConnection getConnection(GamePlayer gamePlayer) {
        return getConnection(gamePlayer.getPlayer());
    }

    public boolean sendPacket(Player player, Packet<?>... packets) {
        var connection = getConnection(player);
        if (connection == null || connection.isDisconnected()) return false;

        for (var packet : packets) {
            connection.sendPacket(packet);
        }

        return true;
    }

    public boolean sendPacket(UUID playerId, Packet<?>... packets) {
        return sendPacket(Bukkit.getPlayer(playerId), packets);
    }

    public boolean sendPacket(String playerName, Packet<?>... packets) {
        return sendPacket(Bukkit.getPlayer(playerName), packets);
    }

    public boolean sendPacket(GamePlayer gamePlayer, Packet<?>... packets) {
        return sendPacket(gamePlayer.getPlayer(), packets);
    }

    @SuppressWarnings("deprecation")
    private void updateProfile(Player player, PlayerProfile profile) {
        getEntity(player).setProfile(profile.getGameProfile());
        player.updateProfile();
    }

    public PlayerProfile setSkin(Player player, String skinUrl, String signature) {
        var profile = player.getPlayerProfile();
        profile.setProperty(new ProfileProperty("skinURL", skinUrl));
        profile.setProperty(new ProfileProperty("skinDigest", signature));
        updateProfile(player, profile);
        return profile;
    }

    public PlayerProfile setSkin(Player player, String skinUrl) {
        return setSkin(player, skinUrl, DigestUtils.sha1Hex(skinUrl));
    }

    public PlayerProfile setCape(Player player, String capeUrl, String signature) {
        var profile = player.getPlayerProfile();
        profile.setProperty(new ProfileProperty("cloakURL", capeUrl));
        profile.setProperty(new ProfileProperty("cloakDigest", signature));
        updateProfile(player, profile);
        return profile;
    }

    public PlayerProfile setCape(Player player, String capeUrl) {
        return setCape(player, capeUrl, DigestUtils.sha1Hex(capeUrl));
    }

    public GameProfile getGameProfile(Player player) {
        return getEntity(player).g;
    }

    public String getProfileProperty(Player player, String key) {
        return getGameProfile(player).properties.get(key).stream()
                .findFirst()
                .orElse(new Property("", ""))
                .getValue();
    }

    public Map<String, String> getProfileProperties(Player player) {
        var map = new HashMap<String, String>();
        for (var e : getGameProfile(player).properties.entries()) {
            map.put(e.getKey(), e.getValue().value);
        }
        return map;
    }

    public Player[] getPlayers(Collection<UUID> ids) {
        return ids.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toArray(Player[]::new);
    }

}
