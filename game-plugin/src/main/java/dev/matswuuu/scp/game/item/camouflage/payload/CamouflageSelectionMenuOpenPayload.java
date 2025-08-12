package dev.matswuuu.scp.game.item.camouflage.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class CamouflageSelectionMenuOpenPayload {

    List<RoleData> roles;

    public record RoleData(String name, String model) {

    }

}
