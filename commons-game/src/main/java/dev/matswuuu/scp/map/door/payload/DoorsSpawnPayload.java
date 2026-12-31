package dev.matswuuu.scp.map.door.payload;

import lombok.Value;

import java.util.Set;
import java.util.UUID;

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

        double[] pos;
        int rotation;

    }

    @Value
    public static class ButtonDTO {

        double[] pos;
        int rotation;

    }

}
