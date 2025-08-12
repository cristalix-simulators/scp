package dev.matswuuu.scp.admin;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Builder
@Value
public class PlayerGameData {

    String playerName;
    String displayName;
    List<RoleData> roleDataList;
    List<String> availableRoles;
    Map<String, Double> possibleRoles;
    String chosenRole;
    String chosenMap;

}
