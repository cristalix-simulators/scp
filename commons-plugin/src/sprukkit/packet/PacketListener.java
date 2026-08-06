package dev.matswuuu.sprukkit.packet;

import net.minecraft.server.v1_12_R1.Packet;
import org.bukkit.entity.Player;

public interface PacketListener<T extends Packet<?>> {

    void onReceive(Player player, T packet);

}
