package dev.matswuuu.scp.lobby.plugin.entity.player;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class RoleData {

    int games; // only wins and loses
    int wins;
    long lastMatch;

    public double getWinRate() {
        return (double) wins / (double) games;
    }

}
