package dev.matswuuu.scp.game.item.camouflage.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

@JsonPayload
@Value
public class CamouflageSelectionChoosePayload {

    String roleName;

}
