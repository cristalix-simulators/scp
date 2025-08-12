package dev.matswuuu.scp.game.map.door.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;
import org.bukkit.util.Vector;

import java.util.Set;
import java.util.UUID;

@JsonPayload
@Value
public class DoorsSpawnPayload {

    Set<DoorDTO> doors;

    @Value
    public static class DoorDTO {

        UUID id;
        int accessLevel;
        Set<BannerDTO> banners;
        Set<ButtonDTO> buttons;
        String text;

    }

    @Value
    public static class BannerDTO {

        Vector pos;
        int rotation;

    }

    @Value
    public static class ButtonDTO {

        Vector pos;
        int rotation;

    }

}
