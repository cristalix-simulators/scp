package dev.matswuuu.scp.map.elevator;

import com.google.common.collect.ArrayListMultimap;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.map.elevator.payload.ElevatorsSpawnPayload;
import dev.matswuuu.scp.map.structure.door.ElevatorStructure;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.structure.door.DoorState;
import dev.matswuuu.scp.map.elevator.payload.ElevatorControlMenuOpenPayload;
import dev.matswuuu.scp.map.elevator.payload.ElevatorUpdatePayload;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.world.BaseWorld;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import gg.cristalix.wada.math.util.MathUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import ru.cristalix.core.event.EventContext;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ElevatorService implements GameLifecycle {

    private static final Duration UPDATE_PERIOD = Duration.ofSeconds(5);
    private static final Duration CLOSE_COOLDOWN = Duration.ofSeconds(6);
    private static final Duration WAIT_COOLDOWN = Duration.ofMillis(2_500);
    private static final ScreenDimmer TELEPORT_SCREEN_DIMMER = ScreenDimmer.builder()
//            .displayTime(0.75)
//            .fadeInTime(0)
//            .fadeOutTime(0.1)
            .displayTime(0.01)
            .fadeInTime(0)
            .fadeOutTime(0.01)
            .build();

    // LinkID + world name
    Object2ObjectMap<String, Elevator> elevatorMap = new Object2ObjectOpenHashMap<>();
    GameSCPMapService gameMapService;
    DoorService doorService;
    MessageService messageService;

    private ElevatorsSpawnPayload buildElevators(Collection<Elevator> elevators) {
        var payloadElevators = new HashSet<ElevatorsSpawnPayload.Elevator>();

        for (var elevator : elevators) {
            var floors = new ArrayList<ElevatorsSpawnPayload.Floor>();
            for (var structure : elevator.getStructures()) {
                var scheme = structure.getScheme();
                var yaw = structure.getYaw();

                var callButton = scheme.getCallButton();
                var callButtonDTO = new ElevatorsSpawnPayload.CallButton(
                        GameUtil.pos(callButton.getLocation(structure)),
                        WorldUtil.degrees360(callButton.getYaw() + yaw)
                );

                var controlButton = scheme.getControlButton();
                var controlButtonDTO = new ElevatorsSpawnPayload.ControlButton(
                        GameUtil.pos(controlButton.getLocation(structure)),
                        WorldUtil.degrees360(controlButton.getYaw() + yaw)
                );

                var floor = new ElevatorsSpawnPayload.Floor(callButtonDTO, controlButtonDTO);
                floors.add(floor);
            }

            var id = elevator.getId();
            payloadElevators.add(new ElevatorsSpawnPayload.Elevator(id, floors));
        }

        return new ElevatorsSpawnPayload(payloadElevators);
    }

    public void sendElevators(GameSCPArena arena, Player player) {
        var worldName = arena.getMap().getWorld().getName();
        var structures = arena.getGameMap().getStructures(ElevatorStructure.class);
        var elevators = structures.stream()
                .map(elevator -> elevator.getLinkId() + worldName)
                .map(elevatorMap::get)
                .collect(Collectors.toSet());

        messageService.send(player, SCPChannel.SPAWN_ELEVATORS, buildElevators(elevators));
        for (var elevator : elevators) {
            update(elevator, player);
        }
    }

    public void updateElevators() {
        var current = System.currentTimeMillis();

        for (var elevator : elevatorMap.values()) {
            updateElevatorPlayers(elevator);

            if (!elevator.isRestingNotified() && elevator.getRestingUntil() <= current) {
                elevator.setRestingNotified(true);
                update(elevator);
            }

            if (elevator.getNextUpdate() > current) continue;
            elevator.setNextUpdate(current + UPDATE_PERIOD.toMillis());

            var waitUntil = elevator.getWaitUntil();
            if (waitUntil > current) continue;

            var currentFloor = elevator.getCurrentFloor();
            var targetFloor = elevator.getTargetFloor();
            if (currentFloor == targetFloor) continue;

            var floor = (int) MathUtil.moveTowards(currentFloor, targetFloor, 1);
            setFloor(elevator, floor);
            log.info("Elevator '{}' current floor is {}", elevator.getId(), floor);

            if (floor == targetFloor) {
                arrive(elevator);
            }
        }
    }

    private void update(Elevator elevator) {
        var id = elevator.getId();
        var currentFloor = elevator.getCurrentFloor();
        var targetFloor = elevator.getTargetFloor();

        var arena = (GameSCPArena) elevator.getStructures().getFirst().getArena();
        var players = arena.getPlayers();
        var payload = buildUpdatePayload(elevator);
        messageService.send(players, SCPChannel.ELEVATOR_UPDATE, payload);
    }

    private void update(Elevator elevator, Player player) {
        var payload = buildUpdatePayload(elevator);
        messageService.send(player, SCPChannel.ELEVATOR_UPDATE, payload);
    }

    private ElevatorUpdatePayload buildUpdatePayload(Elevator elevator) {
        return new ElevatorUpdatePayload(
                elevator.getId(),
                elevator.getCurrentFloor(),
                elevator.getTargetFloor(),
                elevator.isLocked(),
                elevator.getRestingUntil()
        );
    }

    private void setFloor(Elevator elevator, int floor) {
        updateElevatorPlayers(elevator);
        elevator.setCurrentFloor(floor);

        var structure = elevator.getCurrentStructure();
        var elevatorPlayers = elevator.getPlayers();

        Wada.get().getScreenDimmerManager().show(TELEPORT_SCREEN_DIMMER, elevatorPlayers);

        var location = structure.getPlatformLoc1().clone()
                .add(structure.getPlatformLoc2())
                .multiply(0.5)
                .add(0, 2, 0);
        for (var player : elevatorPlayers) {
            player.teleport(location);
        }

        update(elevator);
    }

    private void arrive(Elevator elevator) {
        var waitUntil = System.currentTimeMillis() + WAIT_COOLDOWN.toMillis();
        elevator.setWaitUntil(waitUntil);
        elevator.setRestingUntil(waitUntil);
        elevator.setRestingNotified(false);
        doorService.handleDoor(elevator.getCurrentStructure(), DoorState.OPEN);
        elevator.setArrived(true);
        elevator.setPlayers(Set.of());
        update(elevator);
    }

    /**
     * Блокирует лифты арены, у которых хотя бы один этаж
     * находится в одной из уничтоженных зон
     */
    public void lockElevators(GameSCPArena arena, Set<String> destroyedZones) {
        var worldName = arena.getMap().getWorld().getName();
        for (var e : elevatorMap.entrySet()) {
            var elevator = e.getValue();
            if (!elevator.getWorld().getName().equals(worldName)) continue;
            if (elevator.isLocked()) continue;

            var inDestroyedZone = elevator.getStructures().stream()
                    .map(structure -> structure.getScheme().getZone())
                    .anyMatch(destroyedZones::contains);
            if (!inDestroyedZone) continue;

            elevator.setLocked(true);
            log.info("Locking elevator '{}' for arena {}", elevator.getId(), arena.getData().getId());
            update(elevator);
        }
    }

    private boolean updateElevatorPlayers(Elevator elevator) {
        var structure = elevator.getCurrentStructure();
        var min = structure.getAreaMin();
        var max = structure.getAreaMax();

        var players = WorldUtil.getPlayersInArea(min, max);
        elevator.setPlayers(players);
        return players.isEmpty();
    }

    private void callElevator(Elevator elevator, ElevatorStructure structure) {
        if (elevator.isLocked()) return;
        if (!elevator.isArrived()) return; // If elevator is currently moving
        if (elevator.getWaitUntil() > System.currentTimeMillis()) return;

        var targetFloor = structure.getFloor();
        elevator.setTargetFloor(targetFloor);
        updateElevatorPlayers(elevator);
        elevator.setNextUpdate(System.currentTimeMillis() + UPDATE_PERIOD.toMillis());

        // Open door if elevator is on current floor
        if (elevator.getCurrentFloor() == targetFloor) {
            // Interval between forced closure
            elevator.setWaitUntil(System.currentTimeMillis() + CLOSE_COOLDOWN.toMillis());
            doorService.handleDoor(structure, DoorState.OPEN);
        } else {
            var currentStructure = elevator.getCurrentStructure();
            doorService.handleDoor(currentStructure, DoorState.CLOSED);
            elevator.setArrived(false);
        }

        update(elevator);
        log.info("Called elevator '{}' from floor {} to {}",
                elevator.getId(), elevator.getCurrentFloor(), targetFloor);
    }

    public Elevator getElevator(Player player) {
        var playerWorld = player.getWorld();
        for (var elevator : elevatorMap.values()) {
            if (elevator.getWorld().equals(playerWorld) && elevator.getPlayers().contains(player)) {
                return elevator;
            }
        }
        for (var elevator : elevatorMap.values()) {
            if (elevator.getWorld().equals(playerWorld) && elevator.getController() == player) {
                return elevator;
            }
        }
        return null;
    }

    public void moveElevator(Elevator elevator, int targetFloor) {
        if (elevator.isLocked()) return;
        if (elevator.getCurrentFloor() == targetFloor) return;
        if (!elevator.isArrived()) return;
        if (elevator.getWaitUntil() > System.currentTimeMillis()) return;

        elevator.setNextUpdate(System.currentTimeMillis() + UPDATE_PERIOD.toMillis());
        elevator.setTargetFloor(targetFloor);
        elevator.setArrived(false);
        elevator.setWaitUntil(0);
        var currentStructure = elevator.getCurrentStructure();
        doorService.handleDoor(currentStructure, DoorState.CLOSED);

        update(elevator);
        log.info("Moving elevator '{}' from {} to {}",
                elevator.getId(), elevator.getCurrentFloor(), targetFloor);
    }

    private void openControlMenu(Player player, Elevator elevator) {
        if (isBusy(elevator)) return;

        elevator.setController(player);

        var maxFloor = elevator.getStructures().size();
        var currentFloor = elevator.getCurrentFloor();
        var payload = new ElevatorControlMenuOpenPayload(maxFloor, currentFloor);
        messageService.send(player, SCPChannel.OPEN_ELEVATOR_MENU, payload);
    }

    private boolean isBusy(Elevator elevator) {
        // Elevator is not ready to be operated while moving or settling (resting)
        return !elevator.isArrived() || elevator.getWaitUntil() > System.currentTimeMillis();
    }

    public void handleInteract(SCPSessionPlayer scpPlayer, Block block, BlockFace face) {
        var player = scpPlayer.getPlayer();
        var structure = gameMapService.getStructure(player, block, face);
        if (!(structure instanceof ElevatorStructure elevatorStructure)) return;

        var worldName = block.getWorld().getName();
        var elevator = elevatorMap.get(elevatorStructure.getLinkId() + worldName);
        if (elevator == null) return;
        if (elevator.isLocked()) {
            HudUtil.sendMessage(SCPi18n.SCP_MAP_ELEVATOR_LOCKED, player);
            return;
        }

        var vector = block.getLocation().toVector();

        var scheme = elevatorStructure.getScheme();
        if (scheme.getCallButton().getLocation(elevatorStructure).toBlockLocation().toVector().equals(vector)) {
            callElevator(elevator, elevatorStructure);
        } else if (!isBusy(elevator) && elevator.getStructures().size() <= 2) {
            var targetFloor = (elevator.getCurrentFloor() + 1) % elevator.getStructures().size();
            moveElevator(elevator, targetFloor);
        } else if (!isBusy(elevator)) {
            openControlMenu(player, elevator);
        }
    }

    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var face = event.getBlockFace();
        handleInteract(scpPlayer, block, face);
    }

    private static final int ELEVATOR_UPDATE_TICKS = 20;

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.every(ELEVATOR_UPDATE_TICKS, _ -> updateElevators());
        context.subscribe(PlayerInteractEvent.class, this::onPlayerInteract);

        var map = arena.getGameMap();
        var world = arena.getMap().getWorld();
        var structures = map.getStructures(ElevatorStructure.class);

        // Group by unique id
        var v = ArrayListMultimap.<String, ElevatorStructure>create();
        for (var structure : structures) {
            v.put(structure.getLinkId(), structure);
        }

        var worldName = world.getName();
        for (var key : v.keySet()) {
            var list = v.get(key);
            list.sort(Comparator.comparingInt(ElevatorStructure::getFloor));

            var elevator = new Elevator(key, list, world);
            elevatorMap.put(key + worldName, elevator);

            for (int i = 0; i < list.size(); i++) {
                var structure = list.get(i);
                var state = i == 0 ? DoorState.OPEN : DoorState.CLOSED;
                doorService.updateInstantly(structure, state);
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        BaseWorld map = arena.getMap();
        if (map == null) return;

        var world = map.getWorld();
        elevatorMap.object2ObjectEntrySet().removeIf(e ->
                e.getValue().getWorld().equals(world));
    }

}
