package dev.matswuuu.scp.game.map.elevator;

import dev.matswuuu.scp.game.map.configuration.structure.door.ElevatorStructure;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Elevator {

    final String id;
    final List<ElevatorStructure> structures;
    final World world;

    Set<Player> players = Set.of();

    int currentFloor;
    int targetFloor;
    long waitUntil;
    long nextUpdate;

    boolean shouldOpen;
    boolean arrived = true;

    public ElevatorStructure getCurrentStructure() {
        return structures.get(currentFloor);
    }

}
