package dev.matswuuu.scp.item.camouflage.payload;

import lombok.Value;

import java.util.List;

@Value
public class CamouflageSelectionMenuOpenPayload {

    List<RoleData> roles;

    @Value
    public static class RoleData {

        String name;
        String model;

    }

}
