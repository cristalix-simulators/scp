package dev.matswuuu.scp.player.data;

import dev.matswuuu.scp.match.MatchResult;
import lombok.Data;

import java.util.EnumMap;
import java.util.Map;

@Data
public class RoleDataDocument {

    private Map<MatchResult, Integer> games = new EnumMap<>(MatchResult.class);
    private long lastMatchId = -1;

    public static RoleDataDocument from(RoleData roleData) {
        RoleDataDocument document = new RoleDataDocument();
        document.setGames(new EnumMap<>(roleData.getGames()));
        document.setLastMatchId(roleData.getLastMatchId());
        return document;
    }

    public static RoleData to(RoleDataDocument document) {
        RoleData roleData = new RoleData();
        roleData.setGames(new EnumMap<>(document.getGames()));
        roleData.setLastMatchId(document.getLastMatchId());
        return roleData;
    }

}
