package dev.matswuuu.scp.map.elevator;

import dev.matswuuu.scp.map.structure.door.ElevatorStructure;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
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
    Player controller;

    int currentFloor;
    int targetFloor;
    long waitUntil;
    long nextUpdate;
    long restingUntil;

    boolean restingNotified = true;
    boolean arrived = true;
    boolean locked;

    public ElevatorStructure getCurrentStructure() {
        return structures.get(currentFloor);
    }

}
