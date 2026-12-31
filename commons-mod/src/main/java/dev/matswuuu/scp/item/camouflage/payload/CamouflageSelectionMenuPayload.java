package dev.matswuuu.scp.item.camouflage.payload;

import dev.matswuuu.scp.role.RoleData;
import lombok.Value;

import java.util.List;

@Value
public class CamouflageSelectionMenuPayload {

    List<RoleData> roles;

}
